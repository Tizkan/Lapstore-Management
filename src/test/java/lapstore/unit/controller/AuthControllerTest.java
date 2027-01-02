package lapstore.unit.controller;

import static org.assertj.core.api.Assertions.assertThat;

import lapstore.controller.AuthController;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class AuthControllerTest {

    private final AuthController controller = new AuthController();

    @Test
    void endpoints_shouldReturnExpectedViewNamesAndRedirects() {
        assertThat(controller.home()).isEqualTo("redirect:/products/search");
        assertThat(controller.loginPage()).isEqualTo("login");
        assertThat(controller.accessDenied()).isEqualTo("error/403");
    }
}
