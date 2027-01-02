package lapstore.service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lapstore.repository.InvoiceRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
public class InvoiceCodeGenerator {

    private final Set<String> inFlightCodes = ConcurrentHashMap.newKeySet();

    public synchronized String nextCode(InvoiceRepository invoiceRepo) {
        long nextNumber = invoiceRepo.count() + 1;
        String candidate;
        do {
            candidate = String.format("HD%04d", nextNumber);
            nextNumber++;
        } while (inFlightCodes.contains(candidate)
            || invoiceRepo.findByInvoiceCodeIgnoreCase(candidate).isPresent());

        inFlightCodes.add(candidate);
        final String reserved = candidate;
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCompletion(int status) {
                    inFlightCodes.remove(reserved);
                }
            });
        } else {
            inFlightCodes.remove(reserved);
        }
        return reserved;
    }
}
