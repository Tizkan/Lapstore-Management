package lapstore.dto;

import java.time.LocalDate;
import lapstore.entity.WarrantyRecord;
import lapstore.entity.WarrantyStatus;

public record WarrantyView(
    String invoiceCode,
    String customerName,
    String customerPhone,
    String productCode,
    String productName,
    LocalDate startDate,
    int warrantyMonths,
    LocalDate expiryDate,
    WarrantyStatus status
) {
    public static WarrantyView from(WarrantyRecord w, LocalDate today) {
        var item = w.getInvoiceItem();
        var inv = item.getInvoice();
        return new WarrantyView(
            inv.getInvoiceCode(),
            inv.getCustomer().getFullName(),
            inv.getCustomer().getPhone(),
            item.getProduct().getCode(),
            item.getProduct().getName(),
            w.getStartDate(),
            w.getWarrantyMonths(),
            w.getExpiryDate(),
            w.getStatus(today)
        );
    }
}
