package lapstore.config;

import java.util.List;
import lapstore.entity.UserAccount;
import lapstore.repository.UserAccountRepository;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AuthUserDetailsService implements UserDetailsService {

    private final UserAccountRepository userAccountRepository;

    public AuthUserDetailsService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        String cleanUsername = (username == null) ? "" : username.trim();
        UserAccount account = userAccountRepository.findByUsernameIgnoreCase(cleanUsername)
            .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản."));
        if (!account.isActive()) {
            throw new LockedException("Tài khoản đã bị khóa.");
        }
        return new User(
            account.getUsername(),
            account.getPasswordHash(),
            true,
            true,
            true,
            account.isActive(),
            List.of(new SimpleGrantedAuthority("ROLE_" + account.getRole().name()))
        );
    }
}
