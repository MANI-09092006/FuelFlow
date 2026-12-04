package com.fuelflow.repo;
import com.fuelflow.model.ShiftReading; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ShiftReadingRepository extends JpaRepository<ShiftReading,Long>{ List<ShiftReading> findByShiftId(Long shiftId); }
