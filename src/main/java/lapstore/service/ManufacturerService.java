package lapstore.service;

import java.util.List;
import lapstore.entity.Manufacturer;
import lapstore.exception.BusinessException;
import lapstore.repository.ManufacturerRepository;
import lapstore.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ManufacturerService {

    private final ManufacturerRepository mfgRepo;
    private final ProductRepository productRepo;

    public ManufacturerService(ManufacturerRepository mfgRepo, ProductRepository productRepo) {
        this.mfgRepo = mfgRepo;
        this.productRepo = productRepo;
    }

    public List<Manufacturer> findAll() {
        return mfgRepo.findAllByOrderByNameAsc();
    }

    public Manufacturer findById(Long id) {
        return mfgRepo.findById(id)
            .orElseThrow(() -> new BusinessException("Không tìm thấy hãng sản xuất."));
    }

    @Transactional
    public Manufacturer create(String name, String description) {
        String cleanName = validateName(name);
        String cleanDescription = validateDescription(description);
        if (mfgRepo.existsByNameIgnoreCase(cleanName)) {
            throw new BusinessException("Hãng sản xuất '" + cleanName + "' đã tồn tại.");
        }
        return mfgRepo.save(new Manufacturer(cleanName, cleanDescription));
    }

    @Transactional
    public Manufacturer update(Long id, String name, String description) {
        Manufacturer mfg = findById(id);
        String cleanName = validateName(name);
        String cleanDescription = validateDescription(description);
        mfgRepo.findByNameIgnoreCase(cleanName).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new BusinessException("Hãng sản xuất '" + cleanName + "' đã tồn tại.");
            }
        });
        mfg.setName(cleanName);
        mfg.setDescription(cleanDescription);
        return mfgRepo.save(mfg);
    }

    private String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new BusinessException("Tên hãng sản xuất không được để trống.");
        }
        String cleanName = name.trim();
        if (cleanName.length() > 100) {
            throw new BusinessException("Tên hãng sản xuất không được vượt quá 100 ký tự.");
        }
        return cleanName;
    }

    private String validateDescription(String description) {
        String cleanDescription = description == null ? "" : description.trim();
        if (cleanDescription.length() > 255) {
            throw new BusinessException("Mô tả hãng sản xuất không được vượt quá 255 ký tự.");
        }
        return cleanDescription;
    }

    @Transactional
    public void delete(Long id) {
        Manufacturer mfg = findById(id);
        long productCount = productRepo.countByManufacturerId(id);
        if (productCount > 0) {
            throw new BusinessException(
                "Không thể xóa hãng '" + mfg.getName() + "' vì đang có " + productCount + " sản phẩm thuộc hãng này."
            );
        }
        mfgRepo.delete(mfg);
    }
}
