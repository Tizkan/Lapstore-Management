package lapstore.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lapstore.dto.WarrantyView;
import lapstore.entity.Invoice;
import lapstore.entity.InvoiceItem;
import lapstore.entity.WarrantyRecord;
import lapstore.repository.WarrantyRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WarrantyService {

    private final WarrantyRecordRepository warrantyRepo;

    public WarrantyService(WarrantyRecordRepository warrantyRepo) {
        this.warrantyRepo = warrantyRepo;
    }

    @Transactional
    public List<WarrantyRecord> recordWarranties(Invoice invoice) {
        LocalDate soldDate = invoice.getSoldAt().toLocalDate();
        List<WarrantyRecord> records = new ArrayList<>();
        for (InvoiceItem item : invoice.getItems()) {
            WarrantyRecord record = new WarrantyRecord(item, soldDate, item.getProduct().getWarrantyMonths());
            records.add(warrantyRepo.save(record));
        }
        return records;
    }

    public List<WarrantyView> lookup(String query) {
        LocalDate today = LocalDate.now();
        List<WarrantyRecord> records = (query == null || query.isBlank())
            ? warrantyRepo.findAllDetailed()
            : warrantyRepo.searchDetailed(escapeLikePattern(query.trim()));
        return records.stream().map(w -> WarrantyView.from(w, today)).toList();
    }

    private String escapeLikePattern(String raw) {
        return raw.replace("!", "!!")
            .replace("%", "!%")
            .replace("_", "!_");
    }
}
