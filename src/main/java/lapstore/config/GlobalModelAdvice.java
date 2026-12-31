package lapstore.config;

import lapstore.entity.UserAccount;
import lapstore.repository.UserAccountRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAdvice {

    private final UserAccountRepository userAccountRepository;

    public GlobalModelAdvice(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    @ModelAttribute("currentUser")
    public UserAccount currentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
            || "anonymousUser".equals(authentication.getPrincipal())) {
            return null;
        }
        return userAccountRepository.findByUsernameIgnoreCase(authentication.getName()).orElse(null);
    }
}
