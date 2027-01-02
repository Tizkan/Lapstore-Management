package lapstore.repository;

import java.util.List;
import lapstore.entity.ImportReceipt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImportReceiptRepository extends JpaRepository<ImportReceipt, Long> {
    List<ImportReceipt> findAllByOrderByImportedAtDesc();
}
