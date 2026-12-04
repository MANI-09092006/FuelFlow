package com.fuelflow.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;

@Entity
@Table(name = "shift_assignments")
public class ShiftAssignment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) @JoinColumn(name = "attendant_id")
    private AppUser attendant;
    @ManyToOne(optional = false) @JoinColumn(name = "assigned_by")
    private AppUser assignedBy;
    @Column(name = "shift_date", nullable = false) private LocalDate shiftDate;
    @Column(name = "shift_name", nullable = false, length = 40) private String shiftName;
    @Column(name = "start_time", nullable = false) private LocalTime startTime;
    @Column(name = "end_time", nullable = false) private LocalTime endTime;
    @Column(nullable = false, length = 20) private String status = "ASSIGNED";
    @Column(name = "created_at", nullable = false) private OffsetDateTime createdAt = OffsetDateTime.now();
    @Column(name = "accepted_at") private OffsetDateTime acceptedAt;
    @Column(name = "started_at") private OffsetDateTime startedAt;
    @OneToOne @JoinColumn(name = "shift_id", unique = true) private Shift shift;

    public Long getId(){return id;}
    public AppUser getAttendant(){return attendant;} public void setAttendant(AppUser v){attendant=v;}
    public AppUser getAssignedBy(){return assignedBy;} public void setAssignedBy(AppUser v){assignedBy=v;}
    public LocalDate getShiftDate(){return shiftDate;} public void setShiftDate(LocalDate v){shiftDate=v;}
    public String getShiftName(){return shiftName;} public void setShiftName(String v){shiftName=v;}
    public LocalTime getStartTime(){return startTime;} public void setStartTime(LocalTime v){startTime=v;}
    public LocalTime getEndTime(){return endTime;} public void setEndTime(LocalTime v){endTime=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public OffsetDateTime getCreatedAt(){return createdAt;}
    public OffsetDateTime getAcceptedAt(){return acceptedAt;} public void setAcceptedAt(OffsetDateTime v){acceptedAt=v;}
    public OffsetDateTime getStartedAt(){return startedAt;} public void setStartedAt(OffsetDateTime v){startedAt=v;}
    public Shift getShift(){return shift;} public void setShift(Shift v){shift=v;}
}
