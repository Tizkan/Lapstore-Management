package lapstore.unit.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lapstore.dto.ProductSearchResult;
import lapstore.entity.InventoryItem;
import lapstore.entity.Manufacturer;
import lapstore.entity.Product;
import lapstore.entity.ProductCategory;
import lapstore.repository.InventoryItemRepository;
import lapstore.repository.ProductRepository;
import lapstore.service.ProductSearchService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class ProductSearchServiceTest {

    @Mock private ProductRepository productRepo;
    @Mock private InventoryItemRepository inventoryRepo;
    @InjectMocks private ProductSearchService searchService;

    private Product ramProduct(Long id, String code, String name, Manufacturer mfg, String ddr, String cap) {
        Product p = new Product(code, name, ProductCategory.RAM, new BigDecimal("950000"), 36, mfg);
        ReflectionTestUtils.setField(p, "id", id);
        p.addSpecification("Chuẩn DDR", ddr);
        p.addSpecification("Dung lượng", cap);
        return p;
    }

    @Test
    void searchBySpecs_shouldQueryAllActiveProductsWhenCategoryIsNull() {
        Manufacturer mfg = new Manufacturer("Kingston", "RAM");
        ReflectionTestUtils.setField(mfg, "id", 1L);
        Product p1 = ramProduct(10L, "SP-001", "Kingston Fury", mfg, "DDR4", "16GB");

        when(productRepo.findByActiveTrueOrderByCodeAsc()).thenReturn(List.of(p1));
        when(inventoryRepo.findAllWithProductOrderByCode()).thenReturn(List.of());

        List<ProductSearchResult> results = searchService.searchBySpecs(null, null, null, null);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).quantityOnHand()).isZero();
        assertThat(results.get(0).lowStock()).isFalse();
    }

    @Test
    void searchBySpecs_shouldFilterByManufacturerKeywordAndMultipleSpecsCaseInsensitively() {
        Manufacturer kingston = new Manufacturer("Kingston", "RAM");
        ReflectionTestUtils.setField(kingston, "id", 1L);
        Manufacturer corsair = new Manufacturer("Corsair", "RAM");
        ReflectionTestUtils.setField(corsair, "id", 2L);

        Product p1 = ramProduct(10L, "SP-001", "Kingston Fury 16GB", kingston, "DDR4", "16GB");
        Product p2 = ramProduct(11L, "SP-002", "Corsair 32GB", corsair, "DDR5", "32GB");
        Product p3 = ramProduct(12L, "SP-003", "Kingston Value 8GB", kingston, "DDR4", "8GB");

        when(productRepo.findByActiveTrueAndCategoryOrderByCodeAsc(ProductCategory.RAM)).thenReturn(List.of(p1, p2, p3));
        when(inventoryRepo.findAllWithProductOrderByCode()).thenReturn(List.of(
            new InventoryItem(p1, 12, 5),
            new InventoryItem(p2, 2, 5)
        ));

        List<ProductSearchResult> results = searchService.searchBySpecs(
            ProductCategory.RAM, 1L, "  sp-001 ",
            Map.of("chuẩn ddr", "ddr4", "Dung lượng", "16gb", "Bus", "  ")
        );

        assertThat(results).hasSize(1);
        assertThat(results.get(0).code()).isEqualTo("SP-001");
        assertThat(results.get(0).quantityOnHand()).isEqualTo(12);
        assertThat(results.get(0).lowStock()).isFalse();
    }

    @Test
    void searchBySpecs_shouldFlagLowStockWhenInventoryBelowThreshold() {
        Manufacturer corsair = new Manufacturer("Corsair", "RAM");
        ReflectionTestUtils.setField(corsair, "id", 2L);
        Product p2 = ramProduct(11L, "SP-002", "Corsair 32GB", corsair, "DDR5", "32GB");

        when(productRepo.findByActiveTrueAndCategoryOrderByCodeAsc(ProductCategory.RAM)).thenReturn(List.of(p2));
        when(inventoryRepo.findAllWithProductOrderByCode()).thenReturn(List.of(new InventoryItem(p2, 2, 5)));

        List<ProductSearchResult> results = searchService.searchBySpecs(ProductCategory.RAM, null, "corsair", Map.of());

        assertThat(results).hasSize(1);
        assertThat(results.get(0).lowStock()).isTrue();
    }

    @Test
    void searchBySpecs_shouldExcludeProductWhenAnyRequestedSpecDoesNotMatch() {
        Manufacturer kingston = new Manufacturer("Kingston", "RAM");
        ReflectionTestUtils.setField(kingston, "id", 1L);
        Product p1 = ramProduct(10L, "SP-001", "Kingston Fury", kingston, "DDR4", "16GB");

        when(productRepo.findByActiveTrueAndCategoryOrderByCodeAsc(ProductCategory.RAM)).thenReturn(List.of(p1));
        when(inventoryRepo.findAllWithProductOrderByCode()).thenReturn(List.of());

        List<ProductSearchResult> results = searchService.searchBySpecs(
            ProductCategory.RAM, null, "", Map.of("Chuẩn DDR", "DDR4", "Dung lượng", "64GB")
        );

        assertThat(results).isEmpty();
    }

    @Test
    void getAvailableSpecOptions_shouldReturnEmptyMapWhenCategoryIsNull() {
        assertThat(searchService.getAvailableSpecOptions(null)).isEmpty();
    }

    @Test
    void getAvailableSpecOptions_shouldMergeCategoryDefaultsAndExtraCustomKeysSorted() {
        Manufacturer samsung = new Manufacturer("Samsung", "SSD");
        Product ssd = new Product("SP-005", "SSD 980", ProductCategory.STORAGE, new BigDecimal("1350000"), 60, samsung);
        ssd.addSpecification("Dung lượng", "512GB");
        ssd.addSpecification("Tốc độ đọc", "3500MB/s");

        Product ssd2 = new Product("SP-006", "SSD NV2", ProductCategory.STORAGE, new BigDecimal("1590000"), 36, samsung);
        ssd2.addSpecification("Dung lượng", "1TB");

        when(productRepo.findByActiveTrueAndCategoryOrderByCodeAsc(ProductCategory.STORAGE)).thenReturn(List.of(ssd, ssd2));

        Map<String, Set<String>> opts = searchService.getAvailableSpecOptions(ProductCategory.STORAGE);

        assertThat(opts).containsKeys("Dung lượng", "Chuẩn kết nối", "Loại ổ", "Tốc độ đọc");
        assertThat(opts.get("Dung lượng")).containsExactly("1TB", "512GB");
        assertThat(opts.get("Tốc độ đọc")).containsExactly("3500MB/s");
    }
}
