package lapstore.unit.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import lapstore.controller.ManufacturerController;
import lapstore.entity.Manufacturer;
import lapstore.repository.ManufacturerRepository;
import lapstore.repository.ProductRepository;
import lapstore.service.ManufacturerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class ManufacturerControllerTest {

    @Mock private ManufacturerRepository mfgRepo;
    @Mock private ProductRepository productRepo;

    private ManufacturerController controller;

    @BeforeEach
    void setUp() {
        controller = new ManufacturerController(new ManufacturerService(mfgRepo, productRepo));
    }

    @Test
    void listPage_shouldPopulateManufacturersAndOptionalEditTarget() {
        Manufacturer m = new Manufacturer("Kingston", "RAM");
        when(mfgRepo.findAllByOrderByNameAsc()).thenReturn(List.of(m));
        when(mfgRepo.findById(1L)).thenReturn(Optional.of(m));

        ExtendedModelMap model = new ExtendedModelMap();
        assertThat(controller.listPage(1L, model)).isEqualTo("manufacturers");
        assertThat(model.get("activeMenu")).isEqualTo("manufacturers");
        assertThat(model.get("editManufacturer")).isSameAs(m);

        ExtendedModelMap plain = new ExtendedModelMap();
        assertThat(controller.listPage(null, plain)).isEqualTo("manufacturers");
        assertThat(plain.containsAttribute("editManufacturer")).isFalse();

        when(mfgRepo.findById(999L)).thenReturn(Optional.empty());
        ExtendedModelMap missing = new ExtendedModelMap();
        assertThat(controller.listPage(999L, missing)).isEqualTo("manufacturers");
        assertThat(missing.get("errorMessage").toString()).contains("Không tìm thấy");
    }

    @Test
    void createUpdateAndDelete_shouldHandleSuccessAndBusinessExceptionFlashMessages() {
        when(mfgRepo.existsByNameIgnoreCase("Crucial")).thenReturn(false);
        when(mfgRepo.save(any(Manufacturer.class))).thenAnswer(i -> i.getArgument(0));

        RedirectAttributesModelMap raCreate = new RedirectAttributesModelMap();
        assertThat(controller.create("Crucial", "SSD", raCreate)).isEqualTo("redirect:/admin/manufacturers");
        assertThat(raCreate.getFlashAttributes()).containsKey("successMessage");

        RedirectAttributesModelMap raCreateErr = new RedirectAttributesModelMap();
        assertThat(controller.create("  ", "SSD", raCreateErr)).isEqualTo("redirect:/admin/manufacturers");
        assertThat(raCreateErr.getFlashAttributes()).containsKey("errorMessage");

        Manufacturer existing = new Manufacturer("Crucial", "SSD");
        ReflectionTestUtils.setField(existing, "id", 5L);
        when(mfgRepo.findById(5L)).thenReturn(Optional.of(existing));
        when(mfgRepo.findByNameIgnoreCase("Crucial Pro")).thenReturn(Optional.empty());

        RedirectAttributesModelMap raUpdate = new RedirectAttributesModelMap();
        assertThat(controller.update(5L, "Crucial Pro", "RAM/SSD", raUpdate)).isEqualTo("redirect:/admin/manufacturers");
        assertThat(raUpdate.getFlashAttributes()).containsKey("successMessage");

        RedirectAttributesModelMap raUpdateErr = new RedirectAttributesModelMap();
        assertThat(controller.update(5L, "  ", "", raUpdateErr)).isEqualTo("redirect:/admin/manufacturers");
        assertThat(raUpdateErr.getFlashAttributes()).containsKey("errorMessage");

        when(productRepo.countByManufacturerId(5L)).thenReturn(0L);
        RedirectAttributesModelMap raDelete = new RedirectAttributesModelMap();
        assertThat(controller.delete(5L, raDelete)).isEqualTo("redirect:/admin/manufacturers");
        assertThat(raDelete.getFlashAttributes()).containsKey("successMessage");

        when(productRepo.countByManufacturerId(5L)).thenReturn(3L);
        RedirectAttributesModelMap raDeleteErr = new RedirectAttributesModelMap();
        assertThat(controller.delete(5L, raDeleteErr)).isEqualTo("redirect:/admin/manufacturers");
        assertThat(raDeleteErr.getFlashAttributes()).containsKey("errorMessage");
    }
}
