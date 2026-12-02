package com.fuelflow.repo;
import com.fuelflow.model.Product; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ProductRepository extends JpaRepository<Product,Long>{ List<Product> findByManagerIdAndActiveTrue(Long managerId); java.util.Optional<Product> findByIdAndManagerId(Long id,Long managerId); }
