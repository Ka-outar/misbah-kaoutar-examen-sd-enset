package ma.enset.transferservice.queries;

import lombok.AllArgsConstructor;
import ma.enset.transferservice.events.TransferCreatedEvent;
import ma.enset.transferservice.events.TransferStatusUpdatedEvent;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class TransferEventHandler {
    private final TransferRepository repository;

    @EventHandler
    public void on(TransferCreatedEvent event) {
        Transfer transfer = Transfer.builder()
                .id(event.getId())
                .beneficiaryId(event.getBeneficiaryId())
                .sourceRib(event.getSourceRib())
                .montant(event.getMontant())
                .description(event.getDescription())
                .date(event.getDate())
                .type(event.getType())
                .status(event.getStatus())
                .build();
        repository.save(transfer);
    }

    @EventHandler
    public void on(TransferStatusUpdatedEvent event) {
        repository.findById(event.getId()).ifPresent(transfer -> {
            transfer.setStatus(event.getStatus());
            repository.save(transfer);
        });
    }
}