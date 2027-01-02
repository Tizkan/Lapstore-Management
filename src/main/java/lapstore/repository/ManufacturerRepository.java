package lapstore.repository;

import java.util.List;
import java.util.Optional;
import lapstore.entity.Manufacturer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ManufacturerRepository extends JpaRepository<Manufacturer, Long> {
    Optional<Manufacturer> findByNameIgnoreCase(String name);
    boolean existsByNameIgnoreCase(String name);
    List<Manufacturer> findAllByOrderByNameAsc();
}
