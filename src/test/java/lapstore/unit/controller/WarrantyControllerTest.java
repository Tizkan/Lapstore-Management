package lapstore.unit.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;
import lapstore.controller.WarrantyController;
import lapstore.repository.WarrantyRecordRepository;
import lapstore.service.WarrantyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class WarrantyControllerTest {

    @Mock private WarrantyRecordRepository warrantyRepo;
    private WarrantyController controller;

    @BeforeEach
    void setUp() {
        controller = new WarrantyController(new WarrantyService(warrantyRepo));
    }

    @Test
    void lookupPage_shouldNormalizeNullQueryAndPassLookupResultsToModel() {
        when(warrantyRepo.findAllDetailed()).thenReturn(List.of());
        when(warrantyRepo.searchDetailed("HD0001")).thenReturn(List.of());

        ExtendedModelMap allModel = new ExtendedModelMap();
        assertThat(controller.lookupPage(null, allModel)).isEqualTo("warranties");
        assertThat(allModel.get("activeMenu")).isEqualTo("warranties");
        assertThat(allModel.get("query")).isEqualTo("");
        assertThat(allModel.containsAttribute("warranties")).isTrue();

        ExtendedModelMap filteredModel = new ExtendedModelMap();
        assertThat(controller.lookupPage("HD0001", filteredModel)).isEqualTo("warranties");
        assertThat(filteredModel.get("query")).isEqualTo("HD0001");
    }
}
