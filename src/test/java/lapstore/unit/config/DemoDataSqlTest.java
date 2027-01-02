package lapstore.unit.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Tag("unit")
class DemoDataSqlTest {

    private static final Pattern BCRYPT_PATTERN = Pattern.compile("\\$2[aby]\\$\\d{2}\\$[./A-Za-z0-9]{53}");

    @Test
    void demoDataSql_shouldContainValidBcryptHashesMatchingDefaultPassword123456() throws Exception {
        String sql = Files.readString(Path.of("database", "lapstore_demo_data.sql"), StandardCharsets.UTF_8);
        Matcher matcher = BCRYPT_PATTERN.matcher(sql);
        List<String> hashes = new ArrayList<>();
        while (matcher.find()) {
            hashes.add(matcher.group());
        }

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        assertThat(hashes).hasSize(6);
        assertThat(hashes).allSatisfy(hash -> {
            assertThat(encoder.matches("123456", hash)).isTrue();
            assertThat(encoder.matches("password", hash)).isFalse();
        });
    }
}
