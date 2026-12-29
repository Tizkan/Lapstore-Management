package lapstore.repository;

import java.util.List;
import java.util.Optional;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByCodeIgnoreCase(String code);
    boolean existsByCodeIgnoreCase(String code);
    long countByManufacturerId(Long manufacturerId);
    List<Product> findByActiveTrueOrderByCodeAsc();
    List<Product> findByActiveTrueAndCategoryOrderByCodeAsc(ProductCategory category);
    List<Product> findAllByOrderByActiveDescCodeAsc();
}
