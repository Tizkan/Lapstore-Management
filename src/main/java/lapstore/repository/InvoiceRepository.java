package lapstore.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lapstore.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    Optional<Invoice> findByInvoiceCodeIgnoreCase(String invoiceCode);
    List<Invoice> findAllByOrderBySoldAtDesc();

    @Query("SELECT i FROM Invoice i WHERE i.soldAt >= :from AND i.soldAt < :to ORDER BY i.soldAt DESC")
    List<Invoice> findBySoldAtRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
