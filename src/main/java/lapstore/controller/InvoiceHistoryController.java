package lapstore.controller;

import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.util.List;
import lapstore.exception.BusinessException;
import lapstore.service.InvoiceHistoryService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/sales/history")
public class InvoiceHistoryController {

    private final InvoiceHistoryService invoiceHistoryService;

    public InvoiceHistoryController(InvoiceHistoryService invoiceHistoryService) {
        this.invoiceHistoryService = invoiceHistoryService;
    }

    @GetMapping
    public String historyPage(@RequestParam(required = false) String keyword,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
                              Model model) {
        model.addAttribute("activeMenu", "history");
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        try {
            model.addAttribute("invoices", invoiceHistoryService.searchInvoices(keyword, fromDate, toDate));
        } catch (BusinessException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("invoices", List.of());
        }
        return "sales-history";
    }

    @GetMapping("/{id}")
    public String invoiceDetail(@PathVariable Long id, Model model, HttpServletResponse response) {
        model.addAttribute("activeMenu", "history");
        try {
            model.addAttribute("invoice", invoiceHistoryService.getInvoiceDetail(id));
            return "sales-detail";
        } catch (BusinessException ex) {
            if (response != null) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
            }
            model.addAttribute("statusCode", HttpStatus.NOT_FOUND.value());
            model.addAttribute("errorTitle", "Không tìm thấy hóa đơn");
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("backUrl", "/sales/history");
            model.addAttribute("backLabel", "Quay lại lịch sử");
            return "error/error";
        }
    }
}
