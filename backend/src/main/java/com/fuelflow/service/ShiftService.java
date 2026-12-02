package com.fuelflow.service;

import com.fuelflow.model.*;
import com.fuelflow.repo.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.math.*;
import java.time.OffsetDateTime;
import java.util.*;

@Service
public class ShiftService {
 private final ShiftRepository shifts; private final ShiftReadingRepository readings; private final NozzleRepository nozzles;
 private final UserRepository users; private final ShiftAssignmentRepository assignments; private final JdbcTemplate jdbc;
 public ShiftService(ShiftRepository s,ShiftReadingRepository r,NozzleRepository n,UserRepository u,ShiftAssignmentRepository a,JdbcTemplate j){shifts=s;readings=r;nozzles=n;users=u;assignments=a;jdbc=j;}
 @Transactional public Shift open(String email){
  var user=users.findByEmailIgnoreCase(email).orElseThrow();
  var assignment=assignments.findFirstByAttendantIdAndStatusOrderByShiftDateAscStartTimeAsc(user.getId(),"ACCEPTED")
    .orElseThrow(()->new ResponseStatusException(HttpStatus.FORBIDDEN,"Accept a manager-assigned shift before starting work"));
  return open(email,assignment.getId());
 }
 @Transactional public Shift open(String email,Long assignmentId){
  var user=users.findByEmailIgnoreCase(email).orElseThrow();
  var assignment=assignments.findByIdAndAttendantId(assignmentId,user.getId())
    .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Accepted shift assignment not found"));
  if(!"ACCEPTED".equals(assignment.getStatus())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Accept this assignment before starting work");
  Long managerId=assignment.getAssignedBy().getId();
  // Serialize shift starts for one station so two attendants cannot snapshot the same nozzle meter concurrently.
  jdbc.queryForObject("select id from app_users where id=? for update",Long.class,managerId);
  if(user.getManagerId()==null || !user.getManagerId().equals(managerId)) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"This assignment is not linked to your station manager");
  if(shifts.existsByManagerIdAndStatusIn(managerId,java.util.List.of(ShiftStatus.OPEN,ShiftStatus.SUBMITTED,ShiftStatus.RETURNED)))
   throw new ResponseStatusException(HttpStatus.CONFLICT,"This station already has an open, returned or awaiting-approval shift. Finish manager review before starting the next shift so nozzle opening readings stay correct.");
  var active=nozzles.findByManagerIdAndActiveTrue(managerId); if(active.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Your manager has not configured active nozzles");
  Shift shift=new Shift(); shift.setAttendant(user); shift.setManagerId(managerId); shift=shifts.save(shift);
  for(Nozzle n:active){ShiftReading r=new ShiftReading();r.setShift(shift);r.setNozzle(n);r.setOpeningReading(n.getCurrentMeter());r.setPricePerLitre(n.getProduct().getCurrentPrice());readings.save(r);}
  audit(user.getId(),managerId,"SHIFT_OPENED",shift.getId(),Map.of("status","OPEN","assignmentId",assignmentId)); return shift;
 }
 @Transactional(readOnly=true) public List<Shift> mine(String email){var u=users.findByEmailIgnoreCase(email).orElseThrow();return shifts.findByAttendantIdOrderByOpenedAtDesc(u.getId());}
 @Transactional(readOnly=true) public Shift get(Long id,String email,boolean manager){Shift s=shifts.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Shift not found"));if(!manager&&!s.getAttendant().getEmail().equalsIgnoreCase(email))throw new ResponseStatusException(HttpStatus.FORBIDDEN);return s;}
 @Transactional public void saveReadings(Long id,String email,Map<Long,BigDecimal> closing){
  Shift s=get(id,email,false);ensureEditable(s); if(closing==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Closing readings are required");
  var list=readings.findByShiftId(id);
  for(var r:list){BigDecimal c=closing.get(r.getNozzle().getId());if(c==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter closing reading for nozzle "+r.getNozzle().getCode());
   if(c.compareTo(r.getOpeningReading())<0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Closing reading cannot be lower than opening reading for "+r.getNozzle().getCode());
   BigDecimal litres=c.subtract(r.getOpeningReading());r.setClosingReading(c);r.setLitresSold(litres);r.setSalesAmount(litres.multiply(r.getPricePerLitre()).setScale(2,RoundingMode.HALF_UP));}
  readings.saveAll(list);recalculate(s,list);shifts.save(s);audit(s.getAttendant().getId(),s.getManagerId(),"READINGS_SAVED",id,Map.of("nozzleCount",list.size()));
 }
 @Transactional public void addSaleTransaction(Long shiftId,String email,Long nozzleId,String paymentMethod,BigDecimal amount){
  Shift s=get(shiftId,email,false);ensureEditable(s);
  if(paymentMethod==null || !Set.of("CASH","UPI","CARD").contains(paymentMethod.toUpperCase()) || amount==null || amount.signum()<=0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Choose CASH, UPI or CARD and enter an amount above zero");
  ShiftReading reading=readings.findByShiftId(shiftId).stream().filter(r->r.getNozzle().getId().equals(nozzleId)).findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Nozzle is not part of this shift"));
  jdbc.update("insert into sales_transactions(shift_id,nozzle_id,product_name_snapshot,payment_method,amount,recorded_by) values(?,?,?,?,?,?)",shiftId,nozzleId,reading.getNozzle().getProduct().getName(),paymentMethod.toUpperCase(),amount, s.getAttendant().getId());
  BigDecimal cash=sumTransactions(shiftId,"CASH"),upi=sumTransactions(shiftId,"UPI"),card=sumTransactions(shiftId,"CARD");
  s.setCash(cash);s.setUpi(upi);s.setCard(card);s.setPaymentsEntered(true);recalculate(s,readings.findByShiftId(shiftId));shifts.save(s);
  audit(s.getAttendant().getId(),s.getManagerId(),"SALE_TRANSACTION_ADDED",shiftId,Map.of("nozzle",reading.getNozzle().getCode(),"product",reading.getNozzle().getProduct().getName(),"paymentMethod",paymentMethod.toUpperCase(),"amount",amount));
 }
 private BigDecimal sumTransactions(Long shiftId,String method){BigDecimal x=jdbc.queryForObject("select coalesce(sum(amount),0) from sales_transactions where shift_id=? and payment_method=?",BigDecimal.class,shiftId,method);return x==null?BigDecimal.ZERO:x;}

 @Transactional public void deleteSaleTransaction(Long shiftId,Long transactionId,String email){
  Shift s=get(shiftId,email,false);ensureEditable(s);
  Map<String,Object> tx=jdbc.queryForMap("select id,payment_method,amount from sales_transactions where id=? and shift_id=?",transactionId,shiftId);
  jdbc.update("delete from sales_transactions where id=? and shift_id=?",transactionId,shiftId);
  s.setCash(sumTransactions(shiftId,"CASH"));s.setUpi(sumTransactions(shiftId,"UPI"));s.setCard(sumTransactions(shiftId,"CARD"));
  s.setPaymentsEntered(jdbc.queryForObject("select count(*) from sales_transactions where shift_id=?",Integer.class,shiftId)>0);
  recalculate(s,readings.findByShiftId(shiftId));shifts.save(s);
  audit(s.getAttendant().getId(),s.getManagerId(),"SALE_TRANSACTION_REMOVED",shiftId,Map.of("transactionId",transactionId,"paymentMethod",String.valueOf(tx.get("payment_method")),"amount",String.valueOf(tx.get("amount"))));
 }
 @Transactional(readOnly=true) public List<Map<String,Object>> transactions(Long shiftId,String email){get(shiftId,email,false);return jdbc.queryForList("select t.id,t.nozzle_id,n.code as nozzle_code,t.product_name_snapshot as product_name,t.payment_method,t.amount,t.created_at,u.full_name as recorded_by from sales_transactions t join nozzles n on n.id=t.nozzle_id join app_users u on u.id=t.recorded_by where t.shift_id=? order by t.created_at",shiftId);}
 private BigDecimal differenceLimit(Long managerId){try{jdbc.update("insert into manager_settings(manager_id,difference_limit) values(?,100) on conflict(manager_id) do nothing",managerId);return jdbc.queryForObject("select difference_limit from manager_settings where manager_id=?",BigDecimal.class,managerId);}catch(Exception e){return new BigDecimal("100.00");}}
 private void recalculate(Shift s,List<ShiftReading> rs){BigDecimal sales=rs.stream().map(ShiftReading::getSalesAmount).reduce(BigDecimal.ZERO,BigDecimal::add).setScale(2,RoundingMode.HALF_UP);BigDecimal collection=s.getCash().add(s.getUpi()).add(s.getCard()).setScale(2,RoundingMode.HALF_UP);BigDecimal diff=sales.subtract(collection).setScale(2,RoundingMode.HALF_UP);s.setTotalSales(sales);s.setTotalCollection(collection);s.setDifference(diff);s.setFlagged(diff.abs().compareTo(differenceLimit(s.getManagerId()))>0);}
 @Transactional public void submit(Long id,String email){Shift s=get(id,email,false);ensureEditable(s);var rs=readings.findByShiftId(id);if(rs.isEmpty()||rs.stream().anyMatch(r->r.getClosingReading()==null))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Enter closing readings for every active nozzle");if(!s.isPaymentsEntered())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Record at least one payment transaction before submitting");recalculate(s,rs);s.setStatus(ShiftStatus.SUBMITTED);s.setSubmittedAt(OffsetDateTime.now());s.setReviewedAt(null);s.setReviewedBy(null);s.setManagerRemark(null);shifts.save(s);assignments.findByShiftId(id).ifPresent(a->{a.setStatus("COMPLETED");assignments.save(a);});audit(s.getAttendant().getId(),s.getManagerId(),"SHIFT_SUBMITTED",id,Map.of("difference",s.getDifference(),"flagged",s.isFlagged()));}
 @Transactional public void review(Long id,String managerEmail,boolean approve,String remark){Shift s=shifts.findById(id).orElseThrow();if(s.getStatus()!=ShiftStatus.SUBMITTED)throw new ResponseStatusException(HttpStatus.CONFLICT,"Only submitted shifts can be reviewed");AppUser manager=users.findByEmailIgnoreCase(managerEmail).orElseThrow();if(manager.getRole()!=Role.MANAGER || !Objects.equals(s.getManagerId(),manager.getId()))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"This shift does not belong to your station");if(!approve&&(remark==null||remark.isBlank()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"A remark is required when returning a shift");s.setReviewedBy(manager);s.setReviewedAt(OffsetDateTime.now());s.setManagerRemark(remark);if(approve){s.setStatus(ShiftStatus.APPROVED);for(var r:readings.findByShiftId(id)){r.getNozzle().setCurrentMeter(r.getClosingReading());nozzles.save(r.getNozzle());}}else s.setStatus(ShiftStatus.RETURNED);shifts.save(s);audit(manager.getId(),manager.getId(),approve?"SHIFT_APPROVED":"SHIFT_RETURNED",id,Map.of("remark",remark==null?"":remark));}
 private void ensureEditable(Shift s){if(s.getStatus()!=ShiftStatus.OPEN&&s.getStatus()!=ShiftStatus.RETURNED)throw new ResponseStatusException(HttpStatus.CONFLICT,"Only OPEN or RETURNED shifts can be edited. Approved and submitted shifts are locked.");}
 private void audit(Long actor,Long managerId,String action,Long id,Map<String,?> details){jdbc.update("insert into audit_logs(actor_id,manager_id,action,entity_type,entity_id,details) values(?,? ,?,'SHIFT',?,?::jsonb)",actor,managerId,action,id,new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(details).toString());}
}
