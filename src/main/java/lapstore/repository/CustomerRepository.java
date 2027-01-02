package lapstore.repository;

import java.util.Optional;
import lapstore.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findFirstByPhone(String phone);
    Optional<Customer> findFirstByPhoneAndFullNameIgnoreCase(String phone, String fullName);
}
