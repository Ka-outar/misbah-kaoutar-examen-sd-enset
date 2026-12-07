package ma.enset.beneficiaryservice.queries;

import lombok.AllArgsConstructor;
import ma.enset.beneficiaryservice.events.BeneficiaryCreatedEvent;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class BeneficiaryEventHandler {
    private final BeneficiaryRepository repository;

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        Beneficiary beneficiary = Beneficiary.builder()
                .id(event.getId())
                .nom(event.getNom())
                .prenom(event.getPrenom())
                .rib(event.getRib())
                .type(event.getType())
                .build();
        repository.save(beneficiary);
    }
}