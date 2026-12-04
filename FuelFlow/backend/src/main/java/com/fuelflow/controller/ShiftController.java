package com.fuelflow.controller;
import com.fuelflow.service.ShiftService; import com.fuelflow.repo.*; import com.fuelflow.model.*;
import org.springframework.web.bind.annotation.*; import org.springframework.transaction.annotation.Transactional; import java.security.Principal; import java.math.BigDecimal; import java.util.*;
@RestController @RequestMapping("/api/shifts")
public class ShiftController {
 private final ShiftService service; private final ShiftRepository shifts; private final ShiftReadingRepository readings; private final org.springframework.jdbc.core.JdbcTemplate jdbc;
 public ShiftController(ShiftService s,ShiftRepository r,ShiftReadingRepository rr,org.springframework.jdbc.core.JdbcTemplate j){service=s;shifts=r;readings=rr;jdbc=j;}
 @PostMapping("/open") public Object open(Principal p){return service.open(p.getName());}
 @Transactional(readOnly=true) @GetMapping("/my") public Object mine(Principal p){return service.mine(p.getName()).stream().map(s->view(s)).toList();}
 @Transactional(readOnly=true) @GetMapping("/{id}") public Object get(@PathVariable Long id,Principal p){return view(service.get(id,p.getName(),false));}
 public record ReadingRequest(Map<Long,BigDecimal> closingReadings){}
 @PutMapping("/{id}/readings") public Map<String,String> readings(@PathVariable Long id,@RequestBody ReadingRequest r,Principal p){service.saveReadings(id,p.getName(),r.closingReadings());return Map.of("message","Readings saved");}
 public record TransactionRequest(Long nozzleId,String paymentMethod,BigDecimal amount){}
 @PostMapping("/{id}/transactions") public Map<String,String> addTransaction(@PathVariable Long id,@RequestBody TransactionRequest r,Principal p){service.addSaleTransaction(id,p.getName(),r.nozzleId(),r.paymentMethod(),r.amount());return Map.of("message","Sale transaction recorded");}
 @Transactional(readOnly=true) @GetMapping("/{id}/transactions") public Object transactions(@PathVariable Long id,Principal p){return service.transactions(id,p.getName());}
 @DeleteMapping("/{id}/transactions/{transactionId}") public Map<String,String> deleteTransaction(@PathVariable Long id,@PathVariable Long transactionId,Principal p){service.deleteSaleTransaction(id,transactionId,p.getName());return Map.of("message","Transaction removed");}
 @PostMapping("/{id}/submit") public Map<String,String> submit(@PathVariable Long id,Principal p){service.submit(id,p.getName());return Map.of("message","Shift submitted for manager review");}
 public record ReadingView(Long nozzleId,String nozzleCode,String productName,BigDecimal openingReading,BigDecimal closingReading,BigDecimal pricePerLitre,BigDecimal litresSold,BigDecimal salesAmount){}
 public record ShiftView(Long id,String attendantName,String status,Object openedAt,Object submittedAt,BigDecimal cash,BigDecimal upi,BigDecimal card,BigDecimal totalSales,BigDecimal totalCollection,BigDecimal difference,boolean flagged,String managerRemark,Object reviewedAt,String reviewedBy,List<ReadingView> readings,List<Map<String,Object>> transactions){}
 public ShiftView view(Shift s){List<ReadingView> rr=readings.findByShiftId(s.getId()).stream().map(r->new ReadingView(r.getNozzle().getId(),r.getNozzle().getCode(),r.getNozzle().getProduct().getName(),r.getOpeningReading(),r.getClosingReading(),r.getPricePerLitre(),r.getLitresSold(),r.getSalesAmount())).toList();List<Map<String,Object>> tx=jdbc.queryForList("select t.id,t.nozzle_id,n.code as nozzle_code,t.product_name_snapshot as product_name,t.payment_method,t.amount,t.created_at,u.full_name as recorded_by from sales_transactions t join nozzles n on n.id=t.nozzle_id join app_users u on u.id=t.recorded_by where t.shift_id=? order by t.created_at",s.getId());return new ShiftView(s.getId(),s.getAttendant().getFullName(),s.getStatus().name(),s.getOpenedAt(),s.getSubmittedAt(),s.getCash(),s.getUpi(),s.getCard(),s.getTotalSales(),s.getTotalCollection(),s.getDifference(),s.isFlagged(),s.getManagerRemark(),s.getReviewedAt(),s.getReviewedBy()==null?null:s.getReviewedBy().getFullName(),rr,tx);}
}
