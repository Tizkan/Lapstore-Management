package lapstore.unit.entity;

import static org.assertj.core.api.Assertions.assertThat;

import lapstore.entity.Customer;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class CustomerTest {

    @Test
    void constructorAndSetters_shouldStoreAndUpdateCustomerFields() {
        Customer customer = new Customer("Nguyễn Văn Minh", "0912345678");

        assertThat(customer.getId()).isNull();
        assertThat(customer.getFullName()).isEqualTo("Nguyễn Văn Minh");
        assertThat(customer.getPhone()).isEqualTo("0912345678");

        customer.setFullName("Nguyễn Minh Quân");
        customer.setPhone("0988777666");

        assertThat(customer.getFullName()).isEqualTo("Nguyễn Minh Quân");
        assertThat(customer.getPhone()).isEqualTo("0988777666");
    }
}
