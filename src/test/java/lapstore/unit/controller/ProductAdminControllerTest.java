package lapstore.unit.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import lapstore.controller.ProductAdminController;
import lapstore.entity.InventoryItem;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.repository.ImportItemRepository;
import lapstore.repository.InventoryItemRepository;
import lapstore.repository.InvoiceItemRepository;
import lapstore.repository.ManufacturerRepository;
import lapstore.repository.ProductRepository;
import lapstore.service.ManufacturerService;
import lapstore.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class ProductAdminControllerTest {

    @Mock private ProductRepository productRepo;
    @Mock private ManufacturerRepository mfgRepo;
    @Mock private InventoryItemRepository inventoryRepo;
    @Mock private InvoiceItemRepository invoiceItemRepo;
    @Mock private ImportItemRepository importItemRepo;

    private ProductAdminController controller;

    @BeforeEach
    void setUp() {
        ProductService productService = new ProductService(productRepo, mfgRepo, inventoryRepo, invoiceItemRepo, importItemRepo);
        ManufacturerService manufacturerService = new ManufacturerService(mfgRepo, productRepo);
        controller = new ProductAdminController(productService, manufacturerService);
    }

    @Test
    void listPage_shouldPopulateProductsManufacturersCategoriesAndHandleMissingEditId() {
        Manufacturer m = new Manufacturer("Kingston", "");
        Product p = new Product("SP-001", "RAM", ProductCategory.RAM, new BigDecimal("950000"), 36, m);
        when(productRepo.findAllByOrderByActiveDescCodeAsc()).thenReturn(List.of(p));
        when(mfgRepo.findAllByOrderByNameAsc()).thenReturn(List.of(m));
        when(productRepo.findById(1L)).thenReturn(Optional.of(p));

        ExtendedModelMap model = new ExtendedModelMap();
        assertThat(controller.listPage(1L, model)).isEqualTo("products");
        assertThat(model.get("activeMenu")).isEqualTo("products");
        assertThat(model.get("editProduct")).isSameAs(p);
        assertThat(model.get("categories")).isEqualTo(ProductCategory.values());

        when(productRepo.findById(999L)).thenReturn(Optional.empty());
        ExtendedModelMap missing = new ExtendedModelMap();
        assertThat(controller.listPage(999L, missing)).isEqualTo("products");
        assertThat(missing.get("errorMessage").toString()).contains("Không tìm thấy");
    }

    @Test
    void createUpdateAndDelete_shouldPreserveCommasInSingleSpecValueAndSetFlashAttributes() {
        Manufacturer m = new Manufacturer("Kingston", "");
        when(productRepo.existsByCodeIgnoreCase("SP-200")).thenReturn(false);
        when(mfgRepo.findById(1L)).thenReturn(Optional.of(m));
        when(productRepo.save(any(Product.class))).thenAnswer(i -> i.getArgument(0));
        when(inventoryRepo.save(any(InventoryItem.class))).thenAnswer(i -> i.getArgument(0));

        MockHttpServletRequest createReq = new MockHttpServletRequest();
        createReq.addParameter("specKeys", "Kết nối");
        createReq.addParameter("specValues", "USB-C, Bluetooth");

        RedirectAttributesModelMap raCreate = new RedirectAttributesModelMap();
        assertThat(controller.create("sp-200", "Bàn phím", ProductCategory.KEYBOARD, 1L,
            new BigDecimal("1950000"), 36, 5, createReq, raCreate))
            .isEqualTo("redirect:/admin/products");
        assertThat(raCreate.getFlashAttributes().get("successMessage").toString()).contains("SP-200");

        RedirectAttributesModelMap raCreateErr = new RedirectAttributesModelMap();
        assertThat(controller.create("sp-201", "RAM", ProductCategory.RAM, 1L,
            BigDecimal.ZERO, 36, 5, new MockHttpServletRequest(), raCreateErr))
            .isEqualTo("redirect:/admin/products");
        assertThat(raCreateErr.getFlashAttributes()).containsKey("errorMessage");

        Product existing = new Product("SP-200", "Bàn phím", ProductCategory.KEYBOARD, new BigDecimal("1950000"), 36, m);
        when(productRepo.findById(10L)).thenReturn(Optional.of(existing));

        MockHttpServletRequest updateReq = new MockHttpServletRequest();
        updateReq.addParameter("specKeys", "Kết nối");
        updateReq.addParameter("specValues", "USB-C, Bluetooth");

        RedirectAttributesModelMap raUpdate = new RedirectAttributesModelMap();
        assertThat(controller.update(10L, "Bàn phím Pro", ProductCategory.KEYBOARD, 1L,
            new BigDecimal("2050000"), 36, true, updateReq, raUpdate))
            .isEqualTo("redirect:/admin/products");
        assertThat(raUpdate.getFlashAttributes()).containsKey("successMessage");
        assertThat(existing.getSpecifications()).hasSize(1);
        assertThat(existing.getSpecifications().get(0).getSpecValue()).isEqualTo("USB-C, Bluetooth");

        RedirectAttributesModelMap raUpdateErr = new RedirectAttributesModelMap();
        assertThat(controller.update(10L, " ", ProductCategory.RAM, 1L,
            new BigDecimal("2050000"), 36, true, new MockHttpServletRequest(), raUpdateErr))
            .isEqualTo("redirect:/admin/products");
        assertThat(raUpdateErr.getFlashAttributes()).containsKey("errorMessage");

        when(invoiceItemRepo.countByProductId(10L)).thenReturn(1L);
        RedirectAttributesModelMap raDelete = new RedirectAttributesModelMap();
        assertThat(controller.deleteOrHide(10L, raDelete)).isEqualTo("redirect:/admin/products");
        assertThat(raDelete.getFlashAttributes().get("successMessage").toString()).contains("Ẩn");

        when(productRepo.findById(999L)).thenReturn(Optional.empty());
        RedirectAttributesModelMap raDeleteErr = new RedirectAttributesModelMap();
        assertThat(controller.deleteOrHide(999L, raDeleteErr)).isEqualTo("redirect:/admin/products");
        assertThat(raDeleteErr.getFlashAttributes()).containsKey("errorMessage");
    }
}
