package lapstore.config.seed;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import lapstore.entity.ImportReceipt;
import lapstore.entity.InventoryItem;
import lapstore.entity.Product;
import lapstore.entity.UserAccount;
import lapstore.repository.ImportReceiptRepository;
import lapstore.repository.InventoryItemRepository;
import org.springframework.stereotype.Component;

@Component
public class SampleInventorySeeder {

    private final InventoryItemRepository inventoryRepo;
    private final ImportReceiptRepository importRepo;

    public SampleInventorySeeder(InventoryItemRepository inventoryRepo, ImportReceiptRepository importRepo) {
        this.inventoryRepo = inventoryRepo;
        this.importRepo = importRepo;
    }

    public void seed(Map<String, Product> products, UserAccount admin) {
        inventoryRepo.save(new InventoryItem(products.get("SP-001"), 12, 5));
        inventoryRepo.save(new InventoryItem(products.get("SP-002"), 3, 5));
        inventoryRepo.save(new InventoryItem(products.get("SP-003"), 8, 5));
        inventoryRepo.save(new InventoryItem(products.get("SP-004"), 10, 5));
        inventoryRepo.save(new InventoryItem(products.get("SP-005"), 4, 5));
        inventoryRepo.save(new InventoryItem(products.get("SP-006"), 15, 5));
        inventoryRepo.save(new InventoryItem(products.get("SP-007"), 2, 5));
        inventoryRepo.save(new InventoryItem(products.get("SP-008"), 9, 4));

        ImportReceipt rec = new ImportReceipt("PN0001", LocalDateTime.now().minusDays(10), "Nhập lô hàng tháng 12", admin);
        rec.addItem(products.get("SP-001"), 20, new BigDecimal("700000"));
        rec.addItem(products.get("SP-005"), 10, new BigDecimal("1020000"));
        importRepo.save(rec);
    }
}
