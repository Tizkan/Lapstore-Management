package lapstore.repository;

import java.util.List;
import lapstore.entity.WarrantyRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WarrantyRecordRepository extends JpaRepository<WarrantyRecord, Long> {

    @Query("""
        SELECT w FROM WarrantyRecord w
        JOIN FETCH w.invoiceItem ii
        JOIN FETCH ii.invoice inv
        JOIN FETCH inv.customer c
        JOIN FETCH ii.product p
        ORDER BY inv.soldAt DESC, w.id DESC
        """)
    List<WarrantyRecord> findAllDetailed();

    @Query("""
        SELECT w FROM WarrantyRecord w
        JOIN FETCH w.invoiceItem ii
        JOIN FETCH ii.invoice inv
        JOIN FETCH inv.customer c
        JOIN FETCH ii.product p
        WHERE LOWER(inv.invoiceCode) LIKE LOWER(CONCAT('%', :q, '%')) ESCAPE '!'
           OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :q, '%')) ESCAPE '!'
           OR c.phone LIKE CONCAT('%', :q, '%') ESCAPE '!'
           OR LOWER(p.code) LIKE LOWER(CONCAT('%', :q, '%')) ESCAPE '!'
           OR LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%')) ESCAPE '!'
        ORDER BY inv.soldAt DESC, w.id DESC
        """)
    List<WarrantyRecord> searchDetailed(@Param("q") String query);
}
