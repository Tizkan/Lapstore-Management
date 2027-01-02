package lapstore.repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import lapstore.entity.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    Optional<InventoryItem> findByProductId(Long productId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM InventoryItem i WHERE i.product.id = :productId")
    Optional<InventoryItem> findByProductIdForUpdate(@Param("productId") Long productId);

    @Query("SELECT i FROM InventoryItem i JOIN FETCH i.product p JOIN FETCH p.manufacturer ORDER BY p.code ASC")
    List<InventoryItem> findAllWithProductOrderByCode();
}
