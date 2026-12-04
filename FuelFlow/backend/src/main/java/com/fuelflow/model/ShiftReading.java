package com.fuelflow.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="shift_readings", uniqueConstraints=@UniqueConstraint(columnNames={"shift_id","nozzle_id"}))
public class ShiftReading {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="shift_id") private Shift shift;
 @ManyToOne(optional=false) @JoinColumn(name="nozzle_id") private Nozzle nozzle;
 @Column(name="opening_reading",nullable=false,precision=14,scale=3) private BigDecimal openingReading;
 @Column(name="closing_reading",precision=14,scale=3) private BigDecimal closingReading;
 @Column(name="price_per_litre",nullable=false,precision=12,scale=3) private BigDecimal pricePerLitre;
 @Column(name="litres_sold",nullable=false,precision=14,scale=3) private BigDecimal litresSold=BigDecimal.ZERO;
 @Column(name="sales_amount",nullable=false,precision=14,scale=2) private BigDecimal salesAmount=BigDecimal.ZERO;
 public Long getId(){return id;} public Shift getShift(){return shift;} public void setShift(Shift v){shift=v;}
 public Nozzle getNozzle(){return nozzle;} public void setNozzle(Nozzle v){nozzle=v;}
 public BigDecimal getOpeningReading(){return openingReading;} public void setOpeningReading(BigDecimal v){openingReading=v;}
 public BigDecimal getClosingReading(){return closingReading;} public void setClosingReading(BigDecimal v){closingReading=v;}
 public BigDecimal getPricePerLitre(){return pricePerLitre;} public void setPricePerLitre(BigDecimal v){pricePerLitre=v;}
 public BigDecimal getLitresSold(){return litresSold;} public void setLitresSold(BigDecimal v){litresSold=v;}
 public BigDecimal getSalesAmount(){return salesAmount;} public void setSalesAmount(BigDecimal v){salesAmount=v;}
}
