package lapstore.config.seed;

import java.util.LinkedHashMap;
import java.util.Map;
import lapstore.entity.Manufacturer;
import lapstore.repository.ManufacturerRepository;
import org.springframework.stereotype.Component;

@Component
public class SampleManufacturerSeeder {

    private final ManufacturerRepository mfgRepo;

    public SampleManufacturerSeeder(ManufacturerRepository mfgRepo) {
        this.mfgRepo = mfgRepo;
    }

    public Map<String, Manufacturer> seed() {
        Map<String, Manufacturer> brands = new LinkedHashMap<>();
        brands.put("Kingston", mfgRepo.save(new Manufacturer("Kingston", "Hãng bộ nhớ RAM và ổ cứng SSD")));
        brands.put("Samsung", mfgRepo.save(new Manufacturer("Samsung", "Hãng ổ cứng SSD NVMe và linh kiện lưu trữ")));
        brands.put("Logitech", mfgRepo.save(new Manufacturer("Logitech", "Hãng chuột và bàn phím máy tính")));
        brands.put("Keychron", mfgRepo.save(new Manufacturer("Keychron", "Hãng bàn phím cơ không dây")));
        brands.put("Corsair", mfgRepo.save(new Manufacturer("Corsair", "Hãng RAM gaming và phụ kiện PC")));
        return brands;
    }
}
