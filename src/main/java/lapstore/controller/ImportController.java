package lapstore.controller;

import java.math.BigDecimal;
import lapstore.exception.BusinessException;
import lapstore.service.InventoryService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/admin/imports")
public class ImportController {

    private final InventoryService inventoryService;

    public ImportController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    public String createImport(@RequestParam Long productId,
                               @RequestParam int quantity,
                               @RequestParam BigDecimal unitCost,
                               @RequestParam(required = false) String note,
                               Authentication authentication,
                               RedirectAttributes ra) {
        try {
            var receipt = inventoryService.importStock(authentication.getName(), productId, quantity, unitCost, note);
            ra.addFlashAttribute("successMessage",
                "Đã lưu phiếu nhập " + receipt.getReceiptCode() + " và cập nhật tồn kho thành công.");
        } catch (BusinessException | IllegalArgumentException ex) {
            ra.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/inventory";
    }
}
