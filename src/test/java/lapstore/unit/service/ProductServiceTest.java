package lapstore.unit.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import lapstore.entity.InventoryItem;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.exception.BusinessException;
import lapstore.repository.ImportItemRepository;
import lapstore.repository.InventoryItemRepository;
import lapstore.repository.InvoiceItemRepository;
import lapstore.repository.ManufacturerRepository;
import lapstore.repository.ProductRepository;
import lapstore.service.ProductService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock private ProductRepository productRepo;
    @Mock private ManufacturerRepository mfgRepo;
    @Mock private InventoryItemRepository inventoryRepo;
    @Mock private InvoiceItemRepository invoiceItemRepo;
    @Mock private ImportItemRepository importItemRepo;
    @InjectMocks private ProductService productService;

    @Test
    void findAllMethods_shouldDelegateToProductRepository() {
        Product p = new Product("SP-001", "RAM", ProductCategory.RAM, new BigDecimal("950000"), 36, new Manufacturer("Kingston", ""));
        when(productRepo.findAllByOrderByActiveDescCodeAsc()).thenReturn(List.of(p));
        when(productRepo.findByActiveTrueOrderByCodeAsc()).thenReturn(List.of(p));

        assertThat(productService.findAllForAdmin()).containsExactly(p);
        assertThat(productService.findAllActive()).containsExactly(p);
    }

    @Test
    void findById_shouldThrowWhenProductMissing() {
        when(productRepo.findById(999L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService.findById(999L))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Không tìm thấy sản phẩm");
    }

    @Test
    void create_shouldNormalizeCodeAttachSpecsAndClampNegativeThreshold() {
        Manufacturer kingston = new Manufacturer("Kingston", "RAM");
        when(productRepo.existsByCodeIgnoreCase("SP-099")).thenReturn(false);
        when(mfgRepo.findById(1L)).thenReturn(Optional.of(kingston));
        when(productRepo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        when(inventoryRepo.save(any(InventoryItem.class))).thenAnswer(inv -> inv.getArgument(0));

        Product created = productService.create(
            " sp-099 ", " RAM Kingston 32GB ", ProductCategory.RAM, 1L,
            new BigDecimal("1850000"), 36, -3,
            List.of("Chuẩn DDR", "Dung lượng", " "), List.of("DDR5", "32GB", "ignored")
        );

        assertThat(created.getCode()).isEqualTo("SP-099");
        assertThat(created.getName()).isEqualTo("RAM Kingston 32GB");
        assertThat(created.getSpecifications()).hasSize(2);

        ArgumentCaptor<InventoryItem> invCap = ArgumentCaptor.forClass(InventoryItem.class);
        verify(inventoryRepo).save(invCap.capture());
        assertThat(invCap.getValue().getQuantityOnHand()).isZero();
        assertThat(invCap.getValue().getLowStockThreshold()).isZero();
    }

    @Test
    void create_shouldHandleNullSpecListsCleanly() {
        Manufacturer kingston = new Manufacturer("Kingston", "RAM");
        when(productRepo.existsByCodeIgnoreCase("SP-100")).thenReturn(false);
        when(mfgRepo.findById(1L)).thenReturn(Optional.of(kingston));
        when(productRepo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));
        when(inventoryRepo.save(any(InventoryItem.class))).thenAnswer(inv -> inv.getArgument(0));

        Product created = productService.create("SP-100", "Mouse", ProductCategory.MOUSE, 1L,
            new BigDecimal("500000"), 12, 5, null, null);

        assertThat(created.getSpecifications()).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"-100000", "-0.01", "0", "0.00"})
    void create_shouldRejectNonPositiveSellingPrices(String invalidPrice) {
        assertThatThrownBy(() -> productService.create("SP-1", "RAM", ProductCategory.RAM, 1L,
            new BigDecimal(invalidPrice), 12, 5, null, null))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Giá bán");
    }

    @ParameterizedTest
    @ValueSource(ints = {-12, -1, 0})
    void create_shouldRejectNonPositiveWarrantyMonths(int invalidMonths) {
        assertThatThrownBy(() -> productService.create("SP-1", "RAM", ProductCategory.RAM, 1L,
            new BigDecimal("500000"), invalidMonths, 5, null, null))
            .isInstanceOf(BusinessException.class).hasMessageContaining("bảo hành");
    }

    @Test
    void create_shouldRejectBlankCodeNameNullCategoryOrNullPrice() {
        assertThatThrownBy(() -> productService.create("  ", "RAM", ProductCategory.RAM, 1L, new BigDecimal("500000"), 12, 5, null, null))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Mã sản phẩm");
        assertThatThrownBy(() -> productService.create("SP-1", "  ", ProductCategory.RAM, 1L, new BigDecimal("500000"), 12, 5, null, null))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Tên sản phẩm");
        assertThatThrownBy(() -> productService.create("SP-1", "RAM", null, 1L, new BigDecimal("500000"), 12, 5, null, null))
            .isInstanceOf(BusinessException.class).hasMessageContaining("loại sản phẩm");
        assertThatThrownBy(() -> productService.create("SP-1", "RAM", ProductCategory.RAM, 1L, null, 12, 5, null, null))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Giá bán");
    }

    @Test
    void create_shouldRejectDuplicateCodeOrUnknownManufacturer() {
        when(productRepo.existsByCodeIgnoreCase("SP-001")).thenReturn(true);
        assertThatThrownBy(() -> productService.create("SP-001", "RAM", ProductCategory.RAM, 1L, new BigDecimal("500000"), 12, 5, null, null))
            .isInstanceOf(BusinessException.class).hasMessageContaining("đã tồn tại");

        when(productRepo.existsByCodeIgnoreCase("SP-002")).thenReturn(false);
        when(mfgRepo.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService.create("SP-002", "RAM", ProductCategory.RAM, 99L, new BigDecimal("500000"), 12, 5, null, null))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Hãng sản xuất");
    }

    @Test
    void update_shouldReplaceSpecificationsAndUpdateActiveFlag() {
        Manufacturer corsair = new Manufacturer("Corsair", "RAM");
        Product existing = new Product("SP-001", "Old RAM", ProductCategory.RAM, new BigDecimal("900000"), 24, corsair);
        existing.addSpecification("Bus", "2666");

        when(productRepo.findById(1L)).thenReturn(Optional.of(existing));
        when(mfgRepo.findById(2L)).thenReturn(Optional.of(corsair));
        when(productRepo.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product updated = productService.update(
            1L, " New RAM ", ProductCategory.RAM, 2L,
            new BigDecimal("1100000"), 36, false,
            List.of("Bus", "Dung lượng", " "), List.of("3200", "16GB", "x")
        );

        assertThat(updated.getName()).isEqualTo("New RAM");
        assertThat(updated.isActive()).isFalse();
        assertThat(updated.getSellingPrice()).isEqualByComparingTo("1100000");
        assertThat(updated.getSpecifications()).hasSize(2);
    }

    @Test
    void update_shouldRejectMissingManufacturer() {
        Product existing = new Product("SP-001", "RAM", ProductCategory.RAM, new BigDecimal("900000"), 24, new Manufacturer("Kingston", ""));
        when(productRepo.findById(1L)).thenReturn(Optional.of(existing));
        when(mfgRepo.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.update(1L, "RAM", ProductCategory.RAM, 99L, new BigDecimal("900000"), 24, true, null, null))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Hãng sản xuất");
    }

    @Test
    void deleteOrHide_shouldSoftHideWhenProductSoldInInvoices() {
        Product p = new Product("SP-001", "RAM", ProductCategory.RAM, new BigDecimal("950000"), 36, new Manufacturer("Kingston", ""));
        when(productRepo.findById(1L)).thenReturn(Optional.of(p));
        when(invoiceItemRepo.countByProductId(1L)).thenReturn(2L);
        when(importItemRepo.countByProductId(1L)).thenReturn(0L);

        String msg = productService.deleteOrHide(1L);

        assertThat(p.isActive()).isFalse();
        assertThat(msg).contains("Ẩn");
        verify(productRepo).save(p);
        verify(productRepo, never()).delete(any());
    }

    @Test
    void deleteOrHide_shouldSoftHideWhenProductImportedPreviously() {
        Product p = new Product("SP-002", "RAM", ProductCategory.RAM, new BigDecimal("950000"), 36, new Manufacturer("Kingston", ""));
        when(productRepo.findById(2L)).thenReturn(Optional.of(p));
        when(invoiceItemRepo.countByProductId(2L)).thenReturn(0L);
        when(importItemRepo.countByProductId(2L)).thenReturn(1L);

        String msg = productService.deleteOrHide(2L);

        assertThat(p.isActive()).isFalse();
        assertThat(msg).contains("Ẩn");
        verify(productRepo).save(p);
        verify(productRepo, never()).delete(any());
    }

    @Test
    void deleteOrHide_shouldDeleteInventoryThenHardDeleteWhenUnused() {
        Product p = new Product("SP-099", "Unused Mouse", ProductCategory.MOUSE, new BigDecimal("400000"), 12, new Manufacturer("Logitech", ""));
        InventoryItem inv = new InventoryItem(p, 0, 5);
        when(productRepo.findById(99L)).thenReturn(Optional.of(p));
        when(invoiceItemRepo.countByProductId(99L)).thenReturn(0L);
        when(importItemRepo.countByProductId(99L)).thenReturn(0L);
        when(inventoryRepo.findByProductId(99L)).thenReturn(Optional.of(inv));

        String msg = productService.deleteOrHide(99L);

        assertThat(msg).contains("Đã xóa");
        verify(inventoryRepo).delete(inv);
        verify(inventoryRepo).flush();
        verify(productRepo).delete(p);
    }

    @Test
    void deleteOrHide_shouldHardDeleteCleanlyEvenIfInventoryRowMissing() {
        Product p = new Product("SP-098", "Unused KB", ProductCategory.KEYBOARD, new BigDecimal("900000"), 12, new Manufacturer("Keychron", ""));
        when(productRepo.findById(98L)).thenReturn(Optional.of(p));
        when(invoiceItemRepo.countByProductId(98L)).thenReturn(0L);
        when(importItemRepo.countByProductId(98L)).thenReturn(0L);
        when(inventoryRepo.findByProductId(98L)).thenReturn(Optional.empty());

        String msg = productService.deleteOrHide(98L);

        assertThat(msg).contains("Đã xóa");
        verify(inventoryRepo, never()).delete(any());
        verify(productRepo).delete(p);
    }

    @Test
    void create_shouldRejectOverlongCodeNameOrSpecifications() {
        Manufacturer m = new Manufacturer("Kingston", "");
        assertThatThrownBy(() -> productService.create("C".repeat(51), "RAM", ProductCategory.RAM, 1L,
            new BigDecimal("500000"), 12, 5, null, null))
            .isInstanceOf(BusinessException.class).hasMessageContaining("50 ký tự");
        assertThatThrownBy(() -> productService.create("SP-1", "N".repeat(151), ProductCategory.RAM, 1L,
            new BigDecimal("500000"), 12, 5, null, null))
            .isInstanceOf(BusinessException.class).hasMessageContaining("150 ký tự");

        when(productRepo.existsByCodeIgnoreCase("SP-LONG")).thenReturn(false);
        when(mfgRepo.findById(1L)).thenReturn(Optional.of(m));
        assertThatThrownBy(() -> productService.create("SP-LONG", "RAM", ProductCategory.RAM, 1L,
            new BigDecimal("500000"), 12, 5, List.of("K".repeat(51)), List.of("Val")))
            .isInstanceOf(BusinessException.class).hasMessageContaining("50 ký tự");
        assertThatThrownBy(() -> productService.create("SP-LONG", "RAM", ProductCategory.RAM, 1L,
            new BigDecimal("500000"), 12, 5, List.of("Key"), List.of("V".repeat(101))))
            .isInstanceOf(BusinessException.class).hasMessageContaining("100 ký tự");
    }
}
