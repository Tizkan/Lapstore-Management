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
        if (name == null || name.isBlank()) {
            throw new BusinessException("Tên hãng sản xuất không được để trống.");
        }
        String cleanName = name.trim();
        if (mfgRepo.existsByNameIgnoreCase(cleanName)) {
            throw new BusinessException("Hãng sản xuất '" + cleanName + "' đã tồn tại.");
        }
        return mfgRepo.save(new Manufacturer(cleanName, description == null ? "" : description.trim()));
    }

    @Transactional
    public Manufacturer update(Long id, String name, String description) {
        Manufacturer mfg = findById(id);
        if (name == null || name.isBlank()) {
            throw new BusinessException("Tên hãng sản xuất không được để trống.");
        }
        String cleanName = name.trim();
        mfgRepo.findByNameIgnoreCase(cleanName).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new BusinessException("Hãng sản xuất '" + cleanName + "' đã tồn tại.");
            }
        });
        mfg.setName(cleanName);
        mfg.setDescription(description == null ? "" : description.trim());
        return mfgRepo.save(mfg);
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
