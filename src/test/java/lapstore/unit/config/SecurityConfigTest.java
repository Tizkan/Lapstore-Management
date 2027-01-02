package lapstore.unit.config;

import static org.assertj.core.api.Assertions.assertThat;

import lapstore.config.SecurityConfig;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Tag("unit")
class SecurityConfigTest {

    @Test
    void passwordEncoder_shouldReturnBCryptEncoderThatHashesAndVerifiesPasswords() {
        SecurityConfig config = new SecurityConfig();
        PasswordEncoder encoder = config.passwordEncoder();

        assertThat(encoder).isInstanceOf(BCryptPasswordEncoder.class);

        String encoded = encoder.encode("123456");
        assertThat(encoded).isNotEqualTo("123456");
        assertThat(encoded).startsWith("$2a$");
        assertThat(encoder.matches("123456", encoded)).isTrue();
        assertThat(encoder.matches("wrongpass", encoded)).isFalse();
    }
}
