package lapstore.config;

import lapstore.config.seed.SampleAccountSeeder;
import lapstore.config.seed.SampleInventorySeeder;
import lapstore.config.seed.SampleManufacturerSeeder;
import lapstore.config.seed.SampleProductSeeder;
import lapstore.config.seed.SampleSalesSeeder;
import lapstore.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserAccountRepository userRepo;
    private final SampleAccountSeeder accountSeeder;
    private final SampleManufacturerSeeder manufacturerSeeder;
    private final SampleProductSeeder productSeeder;
    private final SampleInventorySeeder inventorySeeder;
    private final SampleSalesSeeder salesSeeder;

    public DataInitializer(UserAccountRepository userRepo,
                           SampleAccountSeeder accountSeeder,
                           SampleManufacturerSeeder manufacturerSeeder,
                           SampleProductSeeder productSeeder,
                           SampleInventorySeeder inventorySeeder,
                           SampleSalesSeeder salesSeeder) {
        this.userRepo = userRepo;
        this.accountSeeder = accountSeeder;
        this.manufacturerSeeder = manufacturerSeeder;
        this.productSeeder = productSeeder;
        this.inventorySeeder = inventorySeeder;
        this.salesSeeder = salesSeeder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepo.count() > 0) {
            return;
        }
        var users = accountSeeder.seed();
        var brands = manufacturerSeeder.seed();
        var products = productSeeder.seed(brands);
        inventorySeeder.seed(products, users.get("admin.nam"));
        salesSeeder.seed(users, products);
    }
}
