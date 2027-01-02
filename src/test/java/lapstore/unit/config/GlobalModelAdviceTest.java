package lapstore.unit.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import lapstore.config.GlobalModelAdvice;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.repository.UserAccountRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;

@Tag("unit")
@ExtendWith(MockitoExtension.class)
class GlobalModelAdviceTest {

    @Mock private UserAccountRepository userAccountRepository;
    @InjectMocks private GlobalModelAdvice globalModelAdvice;

    @Test
    void currentUser_shouldReturnNullForNullUnauthenticatedOrAnonymousAuth() {
        assertThat(globalModelAdvice.currentUser(null)).isNull();

        Authentication unauth = new TestingAuthenticationToken("admin.nam", "pw");
        unauth.setAuthenticated(false);
        assertThat(globalModelAdvice.currentUser(unauth)).isNull();

        Authentication anon = new TestingAuthenticationToken("anonymousUser", "");
        anon.setAuthenticated(true);
        assertThat(globalModelAdvice.currentUser(anon)).isNull();

        verifyNoInteractions(userAccountRepository);
    }

    @Test
    void currentUser_shouldReturnMatchingUserAccountWhenAuthenticated() {
        UserAccount admin = new UserAccount("Nam", "admin.nam", "h", Role.ADMIN);
        when(userAccountRepository.findByUsernameIgnoreCase("admin.nam")).thenReturn(Optional.of(admin));

        Authentication auth = new TestingAuthenticationToken("admin.nam", "pw", "ROLE_ADMIN");
        assertThat(globalModelAdvice.currentUser(auth)).isSameAs(admin);
    }

    @Test
    void currentUser_shouldReturnNullWhenAuthenticatedUserMissingFromRepo() {
        when(userAccountRepository.findByUsernameIgnoreCase("deleted.user")).thenReturn(Optional.empty());

        Authentication auth = new TestingAuthenticationToken("deleted.user", "pw", "ROLE_SALES_STAFF");
        assertThat(globalModelAdvice.currentUser(auth)).isNull();
    }
}
