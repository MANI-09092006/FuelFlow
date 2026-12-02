package com.fuelflow.model;
import jakarta.persistence.*;
import java.time.OffsetDateTime;
@Entity @Table(name="app_users")
public class AppUser {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false, unique=true, length=160) private String email;
 @Column(name="full_name", nullable=false, length=120) private String fullName;
 @Column(nullable=false, length=100) private String passwordHash;
 @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private Role role;
 @Column(nullable=false) private boolean active=true;
 @Column(name="manager_id") private Long managerId;
 @Column(name="worker_invite_code",length=64) private String workerInviteCode;
 @Column(name="created_at", nullable=false) private OffsetDateTime createdAt=OffsetDateTime.now();
 public Long getId(){return id;} public String getEmail(){return email;} public void setEmail(String v){email=v;}
 public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
 public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String v){passwordHash=v;}
 public Role getRole(){return role;} public void setRole(Role v){role=v;}
 public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
 public Long getManagerId(){return managerId;} public void setManagerId(Long v){managerId=v;}
 public String getWorkerInviteCode(){return workerInviteCode;} public void setWorkerInviteCode(String v){workerInviteCode=v;}
}
