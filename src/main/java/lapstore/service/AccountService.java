package lapstore.service;

import java.util.List;
import lapstore.entity.AccountStatus;
import lapstore.entity.Role;
import lapstore.entity.UserAccount;
import lapstore.exception.BusinessException;
import lapstore.repository.UserAccountRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final UserAccountRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public AccountService(UserAccountRepository userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserAccount> findAll() {
        return userRepo.findAllByOrderByIdAsc();
    }

    public UserAccount findById(Long id) {
        return userRepo.findById(id)
            .orElseThrow(() -> new BusinessException("Không tìm thấy tài khoản."));
    }

    @Transactional
    public UserAccount createAccount(String fullName, String username, String rawPassword, Role role) {
        if (fullName == null || fullName.isBlank()) {
            throw new BusinessException("Họ tên không được để trống.");
        }
        String cleanFullName = fullName.trim();
        if (cleanFullName.length() > 100) {
            throw new BusinessException("Họ tên không được vượt quá 100 ký tự.");
        }
        if (username == null || username.isBlank()) {
            throw new BusinessException("Tên đăng nhập không được để trống.");
        }
        String cleanUsername = username.trim();
        if (cleanUsername.length() > 50) {
            throw new BusinessException("Tên đăng nhập không được vượt quá 50 ký tự.");
        }
        if (rawPassword == null || rawPassword.length() < 6) {
            throw new BusinessException("Mật khẩu phải có ít nhất 6 ký tự.");
        }
        if (userRepo.existsByUsernameIgnoreCase(cleanUsername)) {
            throw new BusinessException("Tên đăng nhập '" + cleanUsername + "' đã tồn tại.");
        }
        UserAccount account = new UserAccount(cleanFullName, cleanUsername, passwordEncoder.encode(rawPassword), role);
        return userRepo.save(account);
    }

    @Transactional
    public UserAccount updateAccount(Long id, String fullName, Role role, String newPassword) {
        return updateAccount(id, fullName, role, newPassword, null);
    }

    @Transactional
    public UserAccount updateAccount(Long id, String fullName, Role role, String newPassword, String currentUsername) {
        UserAccount account = findById(id);
        if (fullName == null || fullName.isBlank()) {
            throw new BusinessException("Họ tên không được để trống.");
        }
        String cleanFullName = fullName.trim();
        if (cleanFullName.length() > 100) {
            throw new BusinessException("Họ tên không được vượt quá 100 ký tự.");
        }
        if (currentUsername != null && account.getUsername().equalsIgnoreCase(currentUsername)
                && role != null && role != account.getRole()) {
            throw new BusinessException("Không thể tự thay đổi vai trò của tài khoản đang đăng nhập.");
        }
        account.setFullName(cleanFullName);
        account.setRole(role);
        if (newPassword != null && !newPassword.isBlank()) {
            if (newPassword.length() < 6) {
                throw new BusinessException("Mật khẩu mới phải có ít nhất 6 ký tự.");
            }
            account.setPasswordHash(passwordEncoder.encode(newPassword));
        }
        return userRepo.save(account);
    }

    @Transactional
    public UserAccount toggleLock(Long id, String currentUsername) {
        UserAccount account = findById(id);
        if (account.getUsername().equalsIgnoreCase(currentUsername)) {
            throw new BusinessException("Không thể tự khóa tài khoản đang đăng nhập.");
        }
        if (account.getStatus() == AccountStatus.ACTIVE) {
            account.lock();
        } else {
            account.unlock();
        }
        return userRepo.save(account);
    }
}
