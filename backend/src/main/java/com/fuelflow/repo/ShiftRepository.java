package com.fuelflow.repo;
import com.fuelflow.model.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ShiftRepository extends JpaRepository<Shift,Long>{
 List<Shift> findByAttendantIdOrderByOpenedAtDesc(Long id);
 List<Shift> findByStatusOrderByOpenedAtAsc(ShiftStatus status);
 List<Shift> findByManagerIdAndStatusOrderByOpenedAtAsc(Long managerId,ShiftStatus status);
 List<Shift> findByManagerIdOrderByOpenedAtDesc(Long managerId);
 boolean existsByManagerIdAndStatusIn(Long managerId,java.util.Collection<ShiftStatus> statuses);
}
