package lapstore.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lapstore.entity.ImportReceipt;
import lapstore.entity.InventoryItem;
import lapstore.entity.Product;
import lapstore.entity.UserAccount;
import lapstore.exception.BusinessException;
import lapstore.repository.ImportReceiptRepository;
import lapstore.repository.InventoryItemRepository;
import lapstore.repository.ProductRepository;
import lapstore.repository.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    private final InventoryItemRepository inventoryRepo;
    private final ImportReceiptRepository importRepo;
    private final ProductRepository productRepo;
    private final UserAccountRepository userRepo;

    public InventoryService(InventoryItemRepository inventoryRepo, ImportReceiptRepository importRepo,
                            ProductRepository productRepo, UserAccountRepository userRepo) {
        this.inventoryRepo = inventoryRepo;
        this.importRepo = importRepo;
        this.productRepo = productRepo;
        this.userRepo = userRepo;
    }

    public List<InventoryItem> getStockList() {
        return inventoryRepo.findAllWithProductOrderByCode();
    }

    public List<ImportReceipt> getImportHistory() {
        return importRepo.findAllByOrderByImportedAtDesc();
    }

    public int getQuantityOnHand(Long productId) {
        return inventoryRepo.findByProductId(productId)
            .map(InventoryItem::getQuantityOnHand)
            .orElse(0);
    }

    @Transactional
    public ImportReceipt importStock(String adminUsername, Long productId, int quantity,
                                     BigDecimal unitCost, String note) {
        if (quantity <= 0) {
            throw new BusinessException("Số lượng nhập phải là số nguyên dương.");
        }
        if (unitCost == null || unitCost.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Giá nhập không được âm.");
        }
        String cleanNote = (note == null) ? "" : note.trim();
        if (cleanNote.length() > 255) {
            throw new BusinessException("Ghi chú phiếu nhập không được vượt quá 255 ký tự.");
        }
        Product product = productRepo.findById(productId)
            .orElseThrow(() -> new BusinessException("Sản phẩm không tồn tại."));
        if (!product.isActive()) {
            throw new BusinessException("Sản phẩm '" + product.getName() + "' đã ngừng kinh doanh, không thể nhập hàng.");
        }
        UserAccount admin = userRepo.findByUsernameIgnoreCase(adminUsername)
            .orElseThrow(() -> new BusinessException("Không xác định được tài khoản nhập hàng."));

        InventoryItem inv = inventoryRepo.findByProductIdForUpdate(productId)
            .orElseGet(() -> inventoryRepo.save(new InventoryItem(product, 0, 5)));
        if ((long) inv.getQuantityOnHand() + quantity > Integer.MAX_VALUE) {
            throw new BusinessException("Số lượng nhập vượt quá giới hạn tồn kho cho phép.");
        }
        inv.increase(quantity);
        inventoryRepo.save(inv);

        String code = String.format("PN%04d", importRepo.count() + 1);
        ImportReceipt receipt = new ImportReceipt(code, LocalDateTime.now(), cleanNote, admin);
        receipt.addItem(product, quantity, unitCost);
        return importRepo.save(receipt);
    }

    @Transactional
    public void deductStock(Long productId, int quantity) {
        InventoryItem inv = inventoryRepo.findByProductIdForUpdate(productId)
            .orElseThrow(() -> new BusinessException("Không tìm thấy dữ liệu tồn kho cho sản phẩm."));
        if (!inv.hasEnough(quantity)) {
            throw new BusinessException(
                "Tồn kho sản phẩm '" + inv.getProduct().getName() + "' không đủ. Số lượng còn lại: " + inv.getQuantityOnHand()
            );
        }
        inv.decrease(quantity);
        inventoryRepo.save(inv);
    }
}
