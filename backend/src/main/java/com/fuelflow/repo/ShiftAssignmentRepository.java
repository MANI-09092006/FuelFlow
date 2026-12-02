package com.fuelflow.repo;
import com.fuelflow.model.ShiftAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ShiftAssignmentRepository extends JpaRepository<ShiftAssignment, Long> {
    List<ShiftAssignment> findByAttendantIdOrderByShiftDateDescStartTimeAsc(Long attendantId);
    List<ShiftAssignment> findAllByOrderByShiftDateDescStartTimeAsc();
    List<ShiftAssignment> findByAssignedByIdOrderByShiftDateDescStartTimeAsc(Long managerId);
    java.util.Optional<ShiftAssignment> findByIdAndAttendantId(Long id,Long attendantId);
    java.util.Optional<ShiftAssignment> findFirstByAttendantIdAndStatusOrderByShiftDateAscStartTimeAsc(Long attendantId,String status);
    java.util.Optional<ShiftAssignment> findByShiftId(Long shiftId);
    boolean existsByAttendantIdAndStatus(Long attendantId, String status);
}
