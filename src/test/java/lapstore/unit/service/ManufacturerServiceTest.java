package lapstore.unit.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import lapstore.entity.Manufacturer;
import lapstore.exception.BusinessException;
import lapstore.repository.ManufacturerRepository;
import lapstore.repository.ProductRepository;
import lapstore.service.ManufacturerService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class ManufacturerServiceTest {

    @Mock private ManufacturerRepository mfgRepo;
    @Mock private ProductRepository productRepo;
    @InjectMocks private ManufacturerService manufacturerService;

    @Test
    void findAll_shouldReturnManufacturersOrderedByName() {
        Manufacturer m1 = new Manufacturer("Corsair", "");
        Manufacturer m2 = new Manufacturer("Kingston", "");
        when(mfgRepo.findAllByOrderByNameAsc()).thenReturn(List.of(m1, m2));

        assertThat(manufacturerService.findAll()).containsExactly(m1, m2);
    }

    @Test
    void findById_shouldReturnManufacturerOrThrowWhenMissing() {
        Manufacturer m = new Manufacturer("Kingston", "");
        when(mfgRepo.findById(1L)).thenReturn(Optional.of(m));
        when(mfgRepo.findById(99L)).thenReturn(Optional.empty());

        assertThat(manufacturerService.findById(1L)).isSameAs(m);
        assertThatThrownBy(() -> manufacturerService.findById(99L))
            .isInstanceOf(BusinessException.class).hasMessageContaining("Không tìm thấy hãng");
    }

    @Test
    void create_shouldSaveTrimmedManufacturerAndNormalizeNullDescription() {
        when(mfgRepo.existsByNameIgnoreCase("Asus")).thenReturn(false);
        when(mfgRepo.save(any(Manufacturer.class))).thenAnswer(inv -> inv.getArgument(0));

        Manufacturer saved = manufacturerService.create(" Asus ", null);

        assertThat(saved.getName()).isEqualTo("Asus");
        assertThat(saved.getDescription()).isEmpty();
    }

    @Test
    void create_shouldRejectNullBlankOrDuplicateName() {
        assertThatThrownBy(() -> manufacturerService.create(null, "desc"))
            .isInstanceOf(BusinessException.class).hasMessageContaining("không được để trống");
        assertThatThrownBy(() -> manufacturerService.create("   ", "desc"))
            .isInstanceOf(BusinessException.class).hasMessageContaining("không được để trống");

        when(mfgRepo.existsByNameIgnoreCase("Kingston")).thenReturn(true);
        assertThatThrownBy(() -> manufacturerService.create("Kingston", "RAM"))
            .isInstanceOf(BusinessException.class).hasMessageContaining("đã tồn tại");
    }

    @Test
    void update_shouldAllowKeepingSameNameAndTrimDescription() {
        Manufacturer existing = new Manufacturer("Kingston", "Old");
        ReflectionTestUtils.setField(existing, "id", 1L);
        when(mfgRepo.findById(1L)).thenReturn(Optional.of(existing));
        when(mfgRepo.findByNameIgnoreCase("Kingston")).thenReturn(Optional.of(existing));
        when(mfgRepo.save(any(Manufacturer.class))).thenAnswer(inv -> inv.getArgument(0));

        Manufacturer updated = manufacturerService.update(1L, " Kingston ", " Mô tả mới ");

        assertThat(updated.getName()).isEqualTo("Kingston");
        assertThat(updated.getDescription()).isEqualTo("Mô tả mới");
    }

    @Test
    void update_shouldRejectBlankNameOrCollisionWithAnotherManufacturer() {
        Manufacturer current = new Manufacturer("Corsair", "");
        ReflectionTestUtils.setField(current, "id", 2L);
        Manufacturer other = new Manufacturer("Kingston", "");
        ReflectionTestUtils.setField(other, "id", 1L);

        when(mfgRepo.findById(2L)).thenReturn(Optional.of(current));
        assertThatThrownBy(() -> manufacturerService.update(2L, "  ", "x"))
            .isInstanceOf(BusinessException.class).hasMessageContaining("không được để trống");

        when(mfgRepo.findByNameIgnoreCase("Kingston")).thenReturn(Optional.of(other));
        assertThatThrownBy(() -> manufacturerService.update(2L, "Kingston", "x"))
            .isInstanceOf(BusinessException.class).hasMessageContaining("đã tồn tại");
    }

    @Test
    void delete_shouldDeleteWhenNoProductsReferenceManufacturer() {
        Manufacturer mfg = new Manufacturer("Razer", "Mouse");
        when(mfgRepo.findById(9L)).thenReturn(Optional.of(mfg));
        when(productRepo.countByManufacturerId(9L)).thenReturn(0L);

        manufacturerService.delete(9L);

        verify(mfgRepo).delete(mfg);
    }

    @Test
    void delete_shouldBlockDeletionWhenProductsStillBelongToManufacturer() {
        Manufacturer mfg = new Manufacturer("Kingston", "RAM");
        when(mfgRepo.findById(1L)).thenReturn(Optional.of(mfg));
        when(productRepo.countByManufacturerId(1L)).thenReturn(4L);

        assertThatThrownBy(() -> manufacturerService.delete(1L))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("4 sản phẩm");
        verify(mfgRepo, never()).delete(any());
    }

    @Test
    void createAndUpdate_shouldRejectOverlongNameOrDescription() {
        assertThatThrownBy(() -> manufacturerService.create("M".repeat(101), "ok"))
            .isInstanceOf(BusinessException.class).hasMessageContaining("100 ký tự");
        assertThatThrownBy(() -> manufacturerService.create("ValidBrand", "D".repeat(256)))
            .isInstanceOf(BusinessException.class).hasMessageContaining("255 ký tự");
    }
}
