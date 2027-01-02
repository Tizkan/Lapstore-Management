package lapstore.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import lapstore.entity.UserAccount;
import lapstore.repository.UserAccountRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.filter.OncePerRequestFilter;

public class ActiveAccountFilter extends OncePerRequestFilter {

    private final UserAccountRepository userRepo;

    public ActiveAccountFilter(UserAccountRepository userRepo) {
        this.userRepo = userRepo;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.equals("/login")
            || path.equals("/logout")
            || path.startsWith("/css/")
            || path.startsWith("/js/")
            || path.startsWith("/images/")
            || path.startsWith("/error");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            Optional<UserAccount> accountOpt = userRepo.findByUsernameIgnoreCase(auth.getName());
            if (accountOpt.isPresent()) {
                UserAccount account = accountOpt.get();
                if (!account.isActive()) {
                    SecurityContextHolder.clearContext();
                    HttpSession session = request.getSession(false);
                    if (session != null) {
                        session.invalidate();
                    }
                    response.sendRedirect(request.getContextPath() + "/login?error=locked");
                    return;
                }
                refreshAuthorityIfRoleChanged(request, auth, account);
            }
        }
        filterChain.doFilter(request, response);
    }

    private void refreshAuthorityIfRoleChanged(HttpServletRequest request,
                                               Authentication auth,
                                               UserAccount account) {
        String expectedAuthority = "ROLE_" + account.getRole().name();
        boolean matches = auth.getAuthorities().size() == 1
            && auth.getAuthorities().stream().anyMatch(a -> expectedAuthority.equals(a.getAuthority()));
        if (matches) {
            return;
        }
        var updatedAuth = new UsernamePasswordAuthenticationToken(
            auth.getPrincipal(),
            auth.getCredentials(),
            List.of(new SimpleGrantedAuthority(expectedAuthority))
        );
        updatedAuth.setDetails(auth.getDetails());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(updatedAuth);
        SecurityContextHolder.setContext(context);

        HttpSession session = request.getSession(false);
        if (session != null) {
            session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
        }
    }
}
