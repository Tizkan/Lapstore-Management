package lapstore.unit.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import jakarta.servlet.FilterChain;
import lapstore.config.LoginValidationFilter;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class LoginValidationFilterTest {

    @Mock private FilterChain filterChain;

    private final LoginValidationFilter filter = new LoginValidationFilter();

    @Test
    void doFilter_shouldRedirectToEmptyErrorWhenUsernameOrPasswordIsWhitespace() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/login");
        request.setServletPath("/login");
        request.setParameter("username", "   ");
        request.setParameter("password", "   ");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, filterChain);

        assertThat(response.getRedirectedUrl()).isEqualTo("/login?error=empty");
        verifyNoInteractions(filterChain);
    }

    @Test
    void doFilter_shouldPassThroughWhenBothFieldsContainNonBlankCharacters() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/login");
        request.setServletPath("/login");
        request.setParameter("username", "admin.nam");
        request.setParameter("password", " 123456 ");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, filterChain);

        assertThat(response.getRedirectedUrl()).isNull();
        verify(filterChain).doFilter(request, response);
    }
}
