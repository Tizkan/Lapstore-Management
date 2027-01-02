package lapstore.controller;

import lapstore.entity.Role;
import lapstore.exception.BusinessException;
import lapstore.service.AccountService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/admin/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping
    public String listPage(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("activeMenu", "accounts");
        model.addAttribute("accounts", accountService.findAll());
        model.addAttribute("roles", Role.values());
        if (editId != null) {
            try {
                model.addAttribute("editAccount", accountService.findById(editId));
            } catch (BusinessException ex) {
                model.addAttribute("errorMessage", ex.getMessage());
            }
        }
        return "accounts";
    }

    @PostMapping
    public String create(@RequestParam String fullName,
                         @RequestParam String username,
                         @RequestParam String password,
                         @RequestParam Role role,
                         RedirectAttributes ra) {
        try {
            accountService.createAccount(fullName, username, password, role);
            ra.addFlashAttribute("successMessage", "Đã tạo tài khoản '" + username.trim() + "' thành công.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/accounts";
    }

    @PostMapping("/{id}/update")
    public String update(@PathVariable Long id,
                         @RequestParam String fullName,
                         @RequestParam Role role,
                         @RequestParam(required = false) String newPassword,
                         Authentication authentication,
                         RedirectAttributes ra) {
        try {
            String currentUsername = authentication != null ? authentication.getName() : null;
            accountService.updateAccount(id, fullName, role, newPassword, currentUsername);
            ra.addFlashAttribute("successMessage", "Đã cập nhật thông tin tài khoản.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/accounts";
    }

    @PostMapping("/{id}/toggle-lock")
    public String toggleLock(@PathVariable Long id, Authentication authentication, RedirectAttributes ra) {
        try {
            var acc = accountService.toggleLock(id, authentication.getName());
            ra.addFlashAttribute("successMessage",
                "Tài khoản '" + acc.getUsername() + "' đã chuyển sang trạng thái: " + acc.getStatus().getLabel() + ".");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/accounts";
    }
}
