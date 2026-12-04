package com.fuelflow.model;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="products")
public class Product {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false, unique=true, length=60) private String name;
 @Column(name="current_price", nullable=false, precision=12, scale=3) private BigDecimal currentPrice;
 @Column(nullable=false) private boolean active=true;
 @Column(name="manager_id") private Long managerId;
 public Long getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;}
 public BigDecimal getCurrentPrice(){return currentPrice;} public void setCurrentPrice(BigDecimal v){currentPrice=v;}
 public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
 public Long getManagerId(){return managerId;} public void setManagerId(Long v){managerId=v;}
}
