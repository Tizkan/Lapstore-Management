package lapstore.unit.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import jakarta.servlet.FilterChain;
import java.util.List;
import java.util.Optional;
import lapstore.config.ActiveAccountFilter;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.repository.UserAccountRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class ActiveAccountFilterTest {

    @Mock private UserAccountRepository userRepo;
    @Mock private FilterChain filterChain;

    private ActiveAccountFilter filter;

    @BeforeEach
    void setUp() {
        filter = new ActiveAccountFilter(userRepo);
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilter_shouldInvalidateSessionAndRedirectWhenAccountIsLocked() throws Exception {
        UserAccount locked = new UserAccount("Minh Anh", "nv.minhanh", "h", Role.SALES_STAFF);
        locked.lock();
        when(userRepo.findByUsernameIgnoreCase("nv.minhanh")).thenReturn(Optional.of(locked));

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("nv.minhanh", "N/A", List.of(new SimpleGrantedAuthority("ROLE_SALES_STAFF")))
        );
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/inventory");
        request.setServletPath("/inventory");
        MockHttpSession session = new MockHttpSession();
        request.setSession(session);
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, filterChain);

        assertThat(session.isInvalid()).isTrue();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        assertThat(response.getRedirectedUrl()).isEqualTo("/login?error=locked");
        verifyNoInteractions(filterChain);
    }

    @Test
    void doFilter_shouldRefreshAuthorityImmediatelyWhenRoleChangesInDatabase() throws Exception {
        UserAccount demoted = new UserAccount("Ha", "ha.vt", "h", Role.SALES_STAFF);
        when(userRepo.findByUsernameIgnoreCase("ha.vt")).thenReturn(Optional.of(demoted));

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("ha.vt", "N/A", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")))
        );
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/admin/accounts");
        request.setServletPath("/admin/accounts");
        request.setSession(new MockHttpSession());
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, filterChain);

        var updatedAuth = SecurityContextHolder.getContext().getAuthentication();
        assertThat(updatedAuth.getAuthorities())
            .extracting(Object::toString)
            .containsExactly("ROLE_SALES_STAFF");
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilter_shouldAllowActiveAccountWithMatchingRoleToProceed() throws Exception {
        UserAccount active = new UserAccount("Nam", "admin.nam", "h", Role.ADMIN);
        when(userRepo.findByUsernameIgnoreCase("admin.nam")).thenReturn(Optional.of(active));

        SecurityContextHolder.getContext().setAuthentication(
            new UsernamePasswordAuthenticationToken("admin.nam", "N/A", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")))
        );
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/admin/reports");
        request.setServletPath("/admin/reports");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, filterChain);

        assertThat(response.getRedirectedUrl()).isNull();
        verify(filterChain).doFilter(request, response);
    }
}
