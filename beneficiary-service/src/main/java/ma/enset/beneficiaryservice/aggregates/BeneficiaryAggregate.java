package ma.enset.beneficiaryservice.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.beneficiaryservice.commands.CreateBeneficiaryCommand;
import ma.enset.beneficiaryservice.enums.PersonType;
import ma.enset.beneficiaryservice.events.BeneficiaryCreatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
@NoArgsConstructor
public class BeneficiaryAggregate {
    @AggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType type;

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command) {
        if (!isValidRib(command.getRib())) {
            throw new IllegalArgumentException("RIB invalide : le RIB doit contenir exactement 24 chiffres.");
        }
        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(
                command.getId(),
                command.getNom(),
                command.getPrenom(),
                command.getRib(),
                command.getType()
        ));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.getId();
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.type = event.getType();
    }

    // Simulation de la vérification REST du RIB (24 chiffres numériques)
    private boolean isValidRib(String rib) {
        return rib != null && rib.matches("\\d{24}");
    }
}