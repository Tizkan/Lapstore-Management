package lapstore.controller;

import java.math.BigDecimal;
import java.util.List;
import lapstore.entity.ProductCategory;
import lapstore.exception.BusinessException;
import lapstore.service.ManufacturerService;
import lapstore.service.ProductService;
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
@RequestMapping("/admin/products")
public class ProductAdminController {

    private final ProductService productService;
    private final ManufacturerService manufacturerService;

    public ProductAdminController(ProductService productService, ManufacturerService manufacturerService) {
        this.productService = productService;
        this.manufacturerService = manufacturerService;
    }

    @GetMapping
    public String listPage(@RequestParam(required = false) Long editId, Model model) {
        model.addAttribute("activeMenu", "products");
        model.addAttribute("products", productService.findAllForAdmin());
        model.addAttribute("manufacturers", manufacturerService.findAll());
        model.addAttribute("categories", ProductCategory.values());
        if (editId != null) {
            model.addAttribute("editProduct", productService.findById(editId));
        }
        return "products";
    }

    @PostMapping
    public String create(@RequestParam String code,
                         @RequestParam String name,
                         @RequestParam ProductCategory category,
                         @RequestParam Long manufacturerId,
                         @RequestParam BigDecimal sellingPrice,
                         @RequestParam int warrantyMonths,
                         @RequestParam(defaultValue = "5") int lowStockThreshold,
                         @RequestParam(name = "specKeys", required = false) List<String> specKeys,
                         @RequestParam(name = "specValues", required = false) List<String> specValues,
                         RedirectAttributes ra) {
        try {
            productService.create(code, name, category, manufacturerId, sellingPrice,
                warrantyMonths, lowStockThreshold, specKeys, specValues);
            ra.addFlashAttribute("successMessage", "Đã thêm sản phẩm '" + code.trim().toUpperCase() + "' và khởi tạo tồn kho.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/update")
    public String update(@PathVariable Long id,
                         @RequestParam String name,
                         @RequestParam ProductCategory category,
                         @RequestParam Long manufacturerId,
                         @RequestParam BigDecimal sellingPrice,
                         @RequestParam int warrantyMonths,
                         @RequestParam(defaultValue = "true") boolean active,
                         @RequestParam(name = "specKeys", required = false) List<String> specKeys,
                         @RequestParam(name = "specValues", required = false) List<String> specValues,
                         RedirectAttributes ra) {
        try {
            productService.update(id, name, category, manufacturerId, sellingPrice,
                warrantyMonths, active, specKeys, specValues);
            ra.addFlashAttribute("successMessage", "Đã cập nhật sản phẩm thành công.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/products";
    }

    @PostMapping("/{id}/delete")
    public String deleteOrHide(@PathVariable Long id, RedirectAttributes ra) {
        try {
            String msg = productService.deleteOrHide(id);
            ra.addFlashAttribute("successMessage", msg);
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/products";
    }
}
