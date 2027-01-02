package lapstore.service;

import java.time.LocalDate;
import java.util.List;
import lapstore.entity.Invoice;
import lapstore.exception.BusinessException;
import lapstore.repository.InvoiceRepository;
import org.springframework.stereotype.Service;

@Service
public class InvoiceHistoryService {

    private final InvoiceRepository invoiceRepo;

    public InvoiceHistoryService(InvoiceRepository invoiceRepo) {
        this.invoiceRepo = invoiceRepo;
    }

    public Invoice getInvoiceDetail(Long id) {
        return invoiceRepo.findById(id)
            .orElseThrow(() -> new BusinessException("Không tìm thấy hóa đơn."));
    }

    public List<Invoice> searchInvoices(String keyword, LocalDate fromDate, LocalDate toDate) {
        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new BusinessException("Ngày bắt đầu không được sau ngày kết thúc.");
        }
        List<Invoice> all = invoiceRepo.findAllByOrderBySoldAtDesc();
        String kw = (keyword == null) ? "" : keyword.trim().toLowerCase();

        return all.stream().filter(inv -> matchesFilter(inv, kw, fromDate, toDate)).toList();
    }

    private boolean matchesFilter(Invoice inv, String kw, LocalDate fromDate, LocalDate toDate) {
        if (!kw.isEmpty()) {
            boolean match = inv.getInvoiceCode().toLowerCase().contains(kw)
                || inv.getCustomer().getFullName().toLowerCase().contains(kw)
                || inv.getCustomer().getPhone().contains(kw);
            if (!match) {
                return false;
            }
        }
        LocalDate soldDate = inv.getSoldAt().toLocalDate();
        if (fromDate != null && soldDate.isBefore(fromDate)) {
            return false;
        }
        if (toDate != null && soldDate.isAfter(toDate)) {
            return false;
        }
        return true;
    }
}
