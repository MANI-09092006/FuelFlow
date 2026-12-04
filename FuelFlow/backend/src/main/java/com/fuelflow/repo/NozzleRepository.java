package com.fuelflow.repo;
import com.fuelflow.model.Nozzle; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface NozzleRepository extends JpaRepository<Nozzle,Long>{ List<Nozzle> findByActiveTrue(); List<Nozzle> findByManagerIdAndActiveTrue(Long managerId); java.util.Optional<Nozzle> findByIdAndManagerId(Long id,Long managerId); }
