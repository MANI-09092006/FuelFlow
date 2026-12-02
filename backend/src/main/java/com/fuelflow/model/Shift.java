package com.fuelflow.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
@Entity @Table(name="shifts")
public class Shift {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="attendant_id") private AppUser attendant;
 @Column(name="manager_id") private Long managerId;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private ShiftStatus status=ShiftStatus.OPEN;
 @Column(name="cash_amount",nullable=false,precision=14,scale=2) private BigDecimal cash=BigDecimal.ZERO;
 @Column(name="upi_amount",nullable=false,precision=14,scale=2) private BigDecimal upi=BigDecimal.ZERO;
 @Column(name="card_amount",nullable=false,precision=14,scale=2) private BigDecimal card=BigDecimal.ZERO;
 @Column(name="total_sales",nullable=false,precision=14,scale=2) private BigDecimal totalSales=BigDecimal.ZERO;
 @Column(name="total_collection",nullable=false,precision=14,scale=2) private BigDecimal totalCollection=BigDecimal.ZERO;
 @Column(nullable=false,precision=14,scale=2) private BigDecimal difference=BigDecimal.ZERO;
 @Column(name="flagged",nullable=false) private boolean flagged;
 @Column(name="payments_entered",nullable=false) private boolean paymentsEntered=false;
 @Column(name="opened_at",nullable=false) private OffsetDateTime openedAt=OffsetDateTime.now();
 @Column(name="submitted_at") private OffsetDateTime submittedAt;
 @Column(name="reviewed_at") private OffsetDateTime reviewedAt;
 @ManyToOne @JoinColumn(name="reviewed_by") private AppUser reviewedBy;
 @Column(name="manager_remark",length=500) private String managerRemark;
 public Long getId(){return id;} public Long getManagerId(){return managerId;} public void setManagerId(Long v){managerId=v;} public AppUser getAttendant(){return attendant;} public void setAttendant(AppUser v){attendant=v;}
 public ShiftStatus getStatus(){return status;} public void setStatus(ShiftStatus v){status=v;}
 public BigDecimal getCash(){return cash;} public void setCash(BigDecimal v){cash=v;}
 public BigDecimal getUpi(){return upi;} public void setUpi(BigDecimal v){upi=v;}
 public BigDecimal getCard(){return card;} public void setCard(BigDecimal v){card=v;}
 public BigDecimal getTotalSales(){return totalSales;} public void setTotalSales(BigDecimal v){totalSales=v;}
 public BigDecimal getTotalCollection(){return totalCollection;} public void setTotalCollection(BigDecimal v){totalCollection=v;}
 public BigDecimal getDifference(){return difference;} public void setDifference(BigDecimal v){difference=v;}
 public boolean isFlagged(){return flagged;} public void setFlagged(boolean v){flagged=v;}
 public boolean isPaymentsEntered(){return paymentsEntered;} public void setPaymentsEntered(boolean v){paymentsEntered=v;}
 public OffsetDateTime getOpenedAt(){return openedAt;} public OffsetDateTime getSubmittedAt(){return submittedAt;} public void setSubmittedAt(OffsetDateTime v){submittedAt=v;}
 public OffsetDateTime getReviewedAt(){return reviewedAt;} public void setReviewedAt(OffsetDateTime v){reviewedAt=v;}
 public AppUser getReviewedBy(){return reviewedBy;} public void setReviewedBy(AppUser v){reviewedBy=v;}
 public String getManagerRemark(){return managerRemark;} public void setManagerRemark(String v){managerRemark=v;}
}
