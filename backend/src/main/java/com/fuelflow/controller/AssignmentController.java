package com.fuelflow.controller;

import com.fuelflow.model.*;
import com.fuelflow.repo.*;
import com.fuelflow.service.ShiftService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.security.Principal;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@RestController
@RequestMapping("/api")
public class AssignmentController {
    private final ShiftAssignmentRepository assignments;
    private final UserRepository users;
    private final ShiftService shifts;
    private final JdbcTemplate jdbc;
    public AssignmentController(ShiftAssignmentRepository a, UserRepository u, ShiftService s, JdbcTemplate j){assignments=a;users=u;shifts=s;jdbc=j;}

    public record WorkerOption(Long id, String fullName, String email) {}
    @GetMapping("/manager/workers")
    public List<WorkerOption> workers(Principal p){
        AppUser manager=users.findByEmailIgnoreCase(p.getName()).orElseThrow();
        return users.findByManagerIdAndRoleAndActiveTrue(manager.getId(),Role.ATTENDANT).stream()
            .map(u -> new WorkerOption(u.getId(),u.getFullName(),u.getEmail())).toList();
    }
    public record AssignRequest(Long workerId, LocalDate shiftDate, String shiftName, LocalTime startTime, LocalTime endTime) {}
    @Transactional
    @PostMapping("/manager/assignments")
    public AssignmentView assign(@RequestBody AssignRequest r, Principal p){
        if(r.workerId()==null || r.shiftDate()==null || r.shiftName()==null || r.shiftName().isBlank() || r.startTime()==null || r.endTime()==null || r.startTime().equals(r.endTime()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Fill all shift details and choose different start/end times");
        AppUser worker=users.findById(r.workerId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Worker not found"));
        AppUser manager=users.findByEmailIgnoreCase(p.getName()).orElseThrow();
        if(manager.getRole()!=Role.MANAGER) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if(worker.getRole()!=Role.ATTENDANT || !worker.isActive()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Select an active worker");
        if(worker.getManagerId()==null || !worker.getManagerId().equals(manager.getId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"This worker is not registered under your station invitation code");
        ShiftAssignment a=new ShiftAssignment();a.setAttendant(worker);a.setAssignedBy(manager);a.setShiftDate(r.shiftDate());a.setShiftName(r.shiftName().trim());a.setStartTime(r.startTime());a.setEndTime(r.endTime());
        a=assignments.save(a); audit(manager.getId(),"SHIFT_ASSIGNED",a.getId(),Map.of("worker",worker.getFullName(),"shiftDate",r.shiftDate().toString(),"shiftName",r.shiftName())); return view(a);
    }
    public record AssignmentView(Long id, String workerName, String workerEmail, LocalDate shiftDate, String shiftName, LocalTime startTime, LocalTime endTime, String status, Long shiftId) {}
    private AssignmentView view(ShiftAssignment a){return new AssignmentView(a.getId(),a.getAttendant().getFullName(),a.getAttendant().getEmail(),a.getShiftDate(),a.getShiftName(),a.getStartTime(),a.getEndTime(),a.getStatus(),a.getShift()==null?null:a.getShift().getId());}
    @Transactional(readOnly=true)
    @GetMapping("/manager/assignments")
    public List<AssignmentView> all(Principal p){AppUser m=users.findByEmailIgnoreCase(p.getName()).orElseThrow();return assignments.findByAssignedByIdOrderByShiftDateDescStartTimeAsc(m.getId()).stream().map(this::view).toList();}
    @Transactional(readOnly=true)
    @GetMapping("/assignments/my")
    public List<AssignmentView> mine(Principal p){
        AppUser w=users.findByEmailIgnoreCase(p.getName()).orElseThrow();
        if(w.getRole()!=Role.ATTENDANT) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return assignments.findByAttendantIdOrderByShiftDateDescStartTimeAsc(w.getId()).stream().map(this::view).toList();
    }
    @Transactional
    @PostMapping("/assignments/{id}/accept")
    public AssignmentView accept(@PathVariable Long id, Principal p){
        ShiftAssignment a=owned(id,p);if(!a.getStatus().equals("ASSIGNED"))throw new ResponseStatusException(HttpStatus.CONFLICT,"This assignment is no longer waiting for acceptance");
        a.setStatus("ACCEPTED");a.setAcceptedAt(OffsetDateTime.now());a=assignments.save(a);audit(a.getAttendant().getId(),"SHIFT_ACCEPTED",a.getId(),Map.of("shiftName",a.getShiftName()));return view(a);
    }
    @Transactional
    @PostMapping("/assignments/{id}/start")
    public Map<String,Object> start(@PathVariable Long id, Principal p){
        ShiftAssignment a=owned(id,p);if(!a.getStatus().equals("ACCEPTED"))throw new ResponseStatusException(HttpStatus.CONFLICT,"Accept the shift before starting");
        if(a.getShift()!=null)throw new ResponseStatusException(HttpStatus.CONFLICT,"Shift already started");
        Shift shift=shifts.open(p.getName(),id);a.setShift(shift);a.setStatus("STARTED");a.setStartedAt(OffsetDateTime.now());assignments.save(a);audit(a.getAttendant().getId(),"SHIFT_STARTED",a.getId(),Map.of("shiftId",shift.getId()));
        return Map.of("message","Shift started","shiftId",shift.getId());
    }
    private void audit(Long actor,String action,Long id,Map<String,?> details){
        String json=new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(details).toString();
        Long managerId=jdbc.queryForObject("select manager_id from app_users where id=?",Long.class,actor);
        if(managerId==null) managerId=actor;
        jdbc.update("insert into audit_logs(actor_id,manager_id,action,entity_type,entity_id,details) values(?,?,?,'SHIFT_ASSIGNMENT',?,?::jsonb)",actor,managerId,action,id,json);
    }
    private ShiftAssignment owned(Long id,Principal p){
        ShiftAssignment a=assignments.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Assignment not found"));
        if(!a.getAttendant().getEmail().equalsIgnoreCase(p.getName()))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return a;
    }
}
