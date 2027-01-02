package lapstore.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Arrays;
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
            try {
                model.addAttribute("editProduct", productService.findById(editId));
            } catch (BusinessException ex) {
                model.addAttribute("errorMessage", ex.getMessage());
            }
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
                         HttpServletRequest request,
                         RedirectAttributes ra) {
        try {
            List<String> specKeys = readParamValues(request, "specKeys");
            List<String> specValues = readParamValues(request, "specValues");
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
                         HttpServletRequest request,
                         RedirectAttributes ra) {
        try {
            List<String> specKeys = readParamValues(request, "specKeys");
            List<String> specValues = readParamValues(request, "specValues");
            productService.update(id, name, category, manufacturerId, sellingPrice,
                warrantyMonths, active, specKeys, specValues);
            ra.addFlashAttribute("successMessage", "Đã cập nhật sản phẩm thành công.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin/products";
    }

    private List<String> readParamValues(HttpServletRequest request, String name) {
        if (request == null) {
            return null;
        }
        String[] values = request.getParameterValues(name);
        return values == null ? null : Arrays.asList(values);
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
