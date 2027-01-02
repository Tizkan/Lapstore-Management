package lapstore.repository;

import lapstore.entity.ImportItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImportItemRepository extends JpaRepository<ImportItem, Long> {
    long countByProductId(Long productId);
}
