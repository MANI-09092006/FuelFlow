package com.fuelflow.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="nozzles")
public class Nozzle {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false, unique=true, length=30) private String code;
 @ManyToOne(optional=false) @JoinColumn(name="product_id") private Product product;
 @Column(name="current_meter", nullable=false, precision=14, scale=3) private BigDecimal currentMeter=BigDecimal.ZERO;
 @Column(nullable=false) private boolean active=true;
 @Column(name="manager_id") private Long managerId;
 public Long getId(){return id;} public String getCode(){return code;} public void setCode(String v){code=v;}
 public Product getProduct(){return product;} public void setProduct(Product v){product=v;}
 public BigDecimal getCurrentMeter(){return currentMeter;} public void setCurrentMeter(BigDecimal v){currentMeter=v;}
 public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
 public Long getManagerId(){return managerId;} public void setManagerId(Long v){managerId=v;}
}
