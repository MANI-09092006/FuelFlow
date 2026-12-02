package com.fuelflow.repo;

import com.fuelflow.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    Optional<AppUser> findByWorkerInviteCodeIgnoreCase(String workerInviteCode);
    java.util.List<AppUser> findByManagerIdAndRoleAndActiveTrue(Long managerId, com.fuelflow.model.Role role);
}
