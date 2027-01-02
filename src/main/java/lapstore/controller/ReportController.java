package lapstore.controller;

import java.time.LocalDate;
import lapstore.exception.BusinessException;
import lapstore.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/admin/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public String reportPage(@RequestParam(defaultValue = "revenue") String type,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
                             Model model) {
        LocalDate end = (toDate != null) ? toDate : LocalDate.now();
        LocalDate start = (fromDate != null) ? fromDate : end.minusDays(30);

        model.addAttribute("activeMenu", "reports");
        model.addAttribute("reportType", type);
        model.addAttribute("fromDate", start);
        model.addAttribute("toDate", end);
        model.addAttribute("today", LocalDate.now());

        if ("inventory".equals(type)) {
            model.addAttribute("inventoryReport", reportService.getInventoryReport());
        } else {
            try {
                model.addAttribute("salesReport", reportService.getSalesReport(start, end));
            } catch (BusinessException ex) {
                model.addAttribute("errorMessage", ex.getMessage());
            }
        }
        return "reports";
    }
}
