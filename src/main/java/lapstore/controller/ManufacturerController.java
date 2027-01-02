package lapstore.controller;

import lapstore.exception.BusinessException;
import lapstore.service.ManufacturerService;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/admin/manufacturers")
public class ManufacturerController {

    private final ManufacturerService manufacturerService;

    public ManufacturerController(ManufacturerService manufacturerService) {
        this.manufacturerService = manufacturerService;
    }

    @GetMapping
    public String listPage(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("activeMenu", "manufacturers");
        model.addAttribute("manufacturers", manufacturerService.findAll());
        if (editId != null) {
            try {
                model.addAttribute("editManufacturer", manufacturerService.findById(editId));
            } catch (BusinessException ex) {
                model.addAttribute("errorMessage", ex.getMessage());
            }
        }
        return "manufacturers";
    }

    @PostMapping
    public String create(@RequestParam String name,
                         @RequestParam(required = false) String description,
                         RedirectAttributes ra) {
        try {
            manufacturerService.create(name, description);
            ra.addFlashAttribute("successMessage", "Đã thêm hãng sản xuất '" + name.trim() + "'.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/manufacturers";
    }

    @PostMapping("/{id}/update")
    public String update(@PathVariable Long id,
                         @RequestParam String name,
                         @RequestParam(required = false) String description,
                         RedirectAttributes ra) {
        try {
            manufacturerService.update(id, name, description);
            ra.addFlashAttribute("successMessage", "Đã cập nhật hãng sản xuất.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/manufacturers";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            manufacturerService.delete(id);
            ra.addFlashAttribute("successMessage", "Đã xóa hãng sản xuất.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/manufacturers";
    }
}
