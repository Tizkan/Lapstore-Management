package lapstore.unit.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import lapstore.controller.ProductSearchController;
import lapstore.dto.ProductSearchResult;
import lapstore.entity.InventoryItem;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.repository.InventoryItemRepository;
import lapstore.repository.ManufacturerRepository;
import lapstore.repository.ProductRepository;
import lapstore.service.ManufacturerService;
import lapstore.service.ProductSearchService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.ui.ExtendedModelMap;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class ProductSearchControllerTest {

    @Mock private ProductRepository productRepo;
    @Mock private InventoryItemRepository inventoryRepo;
    @Mock private ManufacturerRepository mfgRepo;

    private ProductSearchController controller;

    @BeforeEach
    void setUp() {
        ProductSearchService searchService = new ProductSearchService(productRepo, inventoryRepo);
        ManufacturerService mfgService = new ManufacturerService(mfgRepo, productRepo);
        controller = new ProductSearchController(searchService, mfgService);
    }

    @Test
    @SuppressWarnings("unchecked")
    void searchPage_shouldDefaultToRamAndExtractTrimmedSpecQueryParams() {
        Manufacturer mfg = new Manufacturer("Kingston", "");
        ReflectionTestUtils.setField(mfg, "id", 1L);
        Product ram = new Product("SP-001", "RAM Fury", ProductCategory.RAM, new BigDecimal("950000"), 36, mfg);
        ReflectionTestUtils.setField(ram, "id", 10L);
        ram.addSpecification("Chuẩn DDR", "DDR4");

        when(mfgRepo.findAllByOrderByNameAsc()).thenReturn(List.of(mfg));
        when(productRepo.findByActiveTrueAndCategoryOrderByCodeAsc(ProductCategory.RAM)).thenReturn(List.of(ram));
        when(inventoryRepo.findAllWithProductOrderByCode()).thenReturn(List.of(new InventoryItem(ram, 8, 5)));

        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addParameter("spec_Chuẩn DDR", " DDR4 ");
        req.addParameter("spec_Bus", "   ");
        req.addParameter("otherParam", "ignored");

        ExtendedModelMap model = new ExtendedModelMap();
        String view = controller.searchPage(null, 1L, null, req, model);

        assertThat(view).isEqualTo("search");
        assertThat(model.get("activeMenu")).isEqualTo("search");
        assertThat(model.get("selectedCategory")).isEqualTo(ProductCategory.RAM);
        assertThat(model.get("keyword")).isEqualTo("");
        assertThat((Map<String, String>) model.get("specFilters")).containsExactly(Map.entry("Chuẩn DDR", "DDR4"));
        assertThat((List<ProductSearchResult>) model.get("results")).hasSize(1);
    }

    @Test
    @SuppressWarnings("unchecked")
    void searchPage_shouldIgnoreStaleSpecFiltersBelongingToAnotherCategory() {
        Manufacturer mfg = new Manufacturer("Samsung", "");
        ReflectionTestUtils.setField(mfg, "id", 2L);
        Product ssd = new Product("SP-005", "SSD Samsung 980", ProductCategory.STORAGE, new BigDecimal("1350000"), 60, mfg);
        ReflectionTestUtils.setField(ssd, "id", 5L);
        ssd.addSpecification("Dung lượng", "512GB");

        when(mfgRepo.findAllByOrderByNameAsc()).thenReturn(List.of(mfg));
        when(productRepo.findByActiveTrueAndCategoryOrderByCodeAsc(ProductCategory.STORAGE)).thenReturn(List.of(ssd));
        when(inventoryRepo.findAllWithProductOrderByCode()).thenReturn(List.of(new InventoryItem(ssd, 4, 5)));

        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addParameter("spec_Chuẩn DDR", "DDR4");

        ExtendedModelMap model = new ExtendedModelMap();
        controller.searchPage(ProductCategory.STORAGE, null, null, req, model);

        assertThat((Map<String, String>) model.get("specFilters")).isEmpty();
        assertThat((List<ProductSearchResult>) model.get("results")).hasSize(1);
    }
}
