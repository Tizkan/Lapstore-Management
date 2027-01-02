package lapstore.unit.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import lapstore.entity.ImportReceipt;
import lapstore.entity.InventoryItem;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.exception.BusinessException;
import lapstore.repository.ImportReceiptRepository;
import lapstore.repository.InventoryItemRepository;
import lapstore.repository.ProductRepository;
import lapstore.repository.UserAccountRepository;
import lapstore.service.InventoryService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock private InventoryItemRepository inventoryRepo;
    @Mock private ImportReceiptRepository importRepo;
    @Mock private ProductRepository productRepo;
    @Mock private UserAccountRepository userRepo;
    @InjectMocks private InventoryService inventoryService;

    private Product sampleRam() {
        return new Product("SP-001", "RAM 16GB", ProductCategory.RAM, new BigDecimal("950000"), 36, new Manufacturer("Kingston", ""));
    }

    @Test
    void readMethods_shouldReturnStockListImportHistoryAndQuantityOnHand() {
        Product p = sampleRam();
        InventoryItem inv = new InventoryItem(p, 12, 5);
        ImportReceipt rec = new ImportReceipt("PN0001", java.time.LocalDateTime.now(), "Lô 1",
            new UserAccount("Nam", "admin.nam", "h", Role.ADMIN));

        when(inventoryRepo.findAllWithProductOrderByCode()).thenReturn(List.of(inv));
        when(importRepo.findAllByOrderByImportedAtDesc()).thenReturn(List.of(rec));
        when(inventoryRepo.findByProductId(1L)).thenReturn(Optional.of(inv));
        when(inventoryRepo.findByProductId(2L)).thenReturn(Optional.empty());

        assertThat(inventoryService.getStockList()).containsExactly(inv);
        assertThat(inventoryService.getImportHistory()).containsExactly(rec);
        assertThat(inventoryService.getQuantityOnHand(1L)).isEqualTo(12);
        assertThat(inventoryService.getQuantityOnHand(2L)).isZero();
    }

    @Test
    void importStock_shouldIncreaseExistingInventoryAndCreateReceipt() {
        Product p = sampleRam();
        UserAccount admin = new UserAccount("Nam", "admin.nam", "hash", Role.ADMIN);
        InventoryItem inv = new InventoryItem(p, 5, 5);

        when(productRepo.findById(1L)).thenReturn(Optional.of(p));
        when(userRepo.findByUsernameIgnoreCase("admin.nam")).thenReturn(Optional.of(admin));
        when(inventoryRepo.findByProductIdForUpdate(1L)).thenReturn(Optional.of(inv));
        when(importRepo.count()).thenReturn(2L);
        when(importRepo.save(any(ImportReceipt.class))).thenAnswer(i -> i.getArgument(0));

        ImportReceipt receipt = inventoryService.importStock("admin.nam", 1L, 20, new BigDecimal("700000"), " Lô mới ");

        assertThat(inv.getQuantityOnHand()).isEqualTo(25);
        assertThat(receipt.getReceiptCode()).isEqualTo("PN0003");
        assertThat(receipt.getNote()).isEqualTo("Lô mới");
        assertThat(receipt.getItems()).hasSize(1);
        verify(inventoryRepo).save(inv);
    }

    @Test
    void importStock_shouldAutoCreateInventoryWhenMissingAndAllowZeroUnitCostAndNullNote() {
        Product p = sampleRam();
        UserAccount admin = new UserAccount("Nam", "admin.nam", "hash", Role.ADMIN);

        when(productRepo.findById(1L)).thenReturn(Optional.of(p));
        when(userRepo.findByUsernameIgnoreCase("admin.nam")).thenReturn(Optional.of(admin));
        when(inventoryRepo.findByProductIdForUpdate(1L)).thenReturn(Optional.empty());
        when(inventoryRepo.save(any(InventoryItem.class))).thenAnswer(i -> i.getArgument(0));
        when(importRepo.count()).thenReturn(0L);
        when(importRepo.save(any(ImportReceipt.class))).thenAnswer(i -> i.getArgument(0));

        ImportReceipt receipt = inventoryService.importStock("admin.nam", 1L, 10, BigDecimal.ZERO, null);

        assertThat(receipt.getReceiptCode()).isEqualTo("PN0001");
        assertThat(receipt.getNote()).isEmpty();
        assertThat(receipt.getItems().get(0).getUnitCost()).isEqualByComparingTo("0");
    }

    @Test
    void importStock_shouldRejectInvalidQuantityOrUnitCost() {
        assertThatThrownBy(() -> inventoryService.importStock("admin.nam", 1L, 0, new BigDecimal("700000"), ""))
            .isInstanceOf(BusinessException.class).hasMessageContaining("nguyên dương");
        assertThatThrownBy(() -> inventoryService.importStock("admin.nam", 1L, -5, new BigDecimal("700000"), ""))
            .isInstanceOf(BusinessException.class).hasMessageContaining("nguyên dương");
        assertThatThrownBy(() -> inventoryService.importStock("admin.nam", 1L, 5, null, ""))
            .isInstanceOf(BusinessException.class).hasMessageContaining("không được âm");
        assertThatThrownBy(() -> inventoryService.importStock("admin.nam", 1L, 5, new BigDecimal("-1"), ""))
            .isInstanceOf(BusinessException.class).hasMessageContaining("không được âm");
    }

    @Test
    void importStock_shouldRejectUnknownProductOrAdminAccount() {
        when(productRepo.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> inventoryService.importStock("admin.nam", 99L, 5, new BigDecimal("700000"), ""))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Sản phẩm không tồn tại");

        when(productRepo.findById(1L)).thenReturn(Optional.of(sampleRam()));
        when(userRepo.findByUsernameIgnoreCase("ghost")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> inventoryService.importStock("ghost", 1L, 5, new BigDecimal("700000"), ""))
            .isInstanceOf(BusinessException.class).hasMessageContaining("tài khoản nhập hàng");
    }

    @Test
    void deductStock_shouldDecreaseWhenSufficientAndThrowWhenMissingOrInsufficient() {
        when(inventoryRepo.findByProductIdForUpdate(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> inventoryService.deductStock(99L, 1))
            .isInstanceOf(BusinessException.class).hasMessageContaining("tồn kho");

        InventoryItem inv = new InventoryItem(sampleRam(), 3, 5);
        when(inventoryRepo.findByProductIdForUpdate(1L)).thenReturn(Optional.of(inv));

        inventoryService.deductStock(1L, 2);
        assertThat(inv.getQuantityOnHand()).isEqualTo(1);
        verify(inventoryRepo).save(inv);

        assertThatThrownBy(() -> inventoryService.deductStock(1L, 5))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("còn lại: 1");
        assertThat(inv.getQuantityOnHand()).isEqualTo(1);
    }

    @Test
    void importStock_shouldRejectOverflowOverlongNoteAndInactiveProduct() {
        assertThatThrownBy(() -> inventoryService.importStock("admin.nam", 1L, 5, new BigDecimal("1000"), "n".repeat(256)))
            .isInstanceOf(BusinessException.class).hasMessageContaining("255 ký tự");

        Product hidden = sampleRam();
        hidden.deactivate();
        when(productRepo.findById(2L)).thenReturn(Optional.of(hidden));
        assertThatThrownBy(() -> inventoryService.importStock("admin.nam", 2L, 5, new BigDecimal("1000"), "ok"))
            .isInstanceOf(BusinessException.class).hasMessageContaining("ngừng kinh doanh");

        Product active = sampleRam();
        UserAccount admin = new UserAccount("Nam", "admin.nam", "h", Role.ADMIN);
        InventoryItem inv = new InventoryItem(active, 1, 5);
        when(productRepo.findById(1L)).thenReturn(Optional.of(active));
        when(userRepo.findByUsernameIgnoreCase("admin.nam")).thenReturn(Optional.of(admin));
        when(inventoryRepo.findByProductIdForUpdate(1L)).thenReturn(Optional.of(inv));

        assertThatThrownBy(() -> inventoryService.importStock("admin.nam", 1L, Integer.MAX_VALUE, new BigDecimal("1000"), "overflow"))
            .isInstanceOf(BusinessException.class).hasMessageContaining("giới hạn tồn kho");
        assertThat(inv.getQuantityOnHand()).isEqualTo(1);
    }
}
