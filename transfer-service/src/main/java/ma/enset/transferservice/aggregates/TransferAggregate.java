package ma.enset.transferservice.aggregates;

import lombok.NoArgsConstructor;
import ma.enset.transferservice.commands.CreateTransferCommand;
import ma.enset.transferservice.commands.UpdateTransferStatusCommand;
import ma.enset.transferservice.enums.TransferStatus;
import ma.enset.transferservice.enums.TransferType;
import ma.enset.transferservice.events.TransferCreatedEvent;
import ma.enset.transferservice.events.TransferStatusUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.time.LocalDateTime;

@Aggregate
@NoArgsConstructor
public class TransferAggregate {
    @AggregateIdentifier
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private double montant;
    private String description;
    private LocalDateTime date;
    private TransferType type;
    private TransferStatus status;

    @CommandHandler
    public TransferAggregate(CreateTransferCommand command) {
        if (command.getMontant() <= 100) {
            throw new IllegalArgumentException("Le montant du virement doit être strictement supérieur à 100 DH.");
        }
        if (!checkAccountBalance(command.getSourceRib(), command.getMontant())) {
            throw new IllegalArgumentException("Solde insuffisant sur le compte source pour couvrir ce virement.");
        }

        AggregateLifecycle.apply(new TransferCreatedEvent(
                command.getId(),
                command.getBeneficiaryId(),
                command.getSourceRib(),
                command.getMontant(),
                command.getDescription(),
                LocalDateTime.now(),
                command.getType(),
                TransferStatus.PENDING
        ));
    }

    @CommandHandler
    public void handle(UpdateTransferStatusCommand command) {
        if (this.status != TransferStatus.PENDING) {
            throw new IllegalStateException("Transition interdite : impossible de modifier un virement déjà à l'état " + this.status);
        }
        if (command.getStatus() == TransferStatus.PENDING) {
            throw new IllegalArgumentException("Le virement est déjà à l'état PENDING.");
        }

        AggregateLifecycle.apply(new TransferStatusUpdatedEvent(
                command.getId(),
                command.getStatus()
        ));
    }

    @EventSourcingHandler
    public void on(TransferCreatedEvent event) {
        this.id = event.getId();
        this.beneficiaryId = event.getBeneficiaryId();
        this.sourceRib = event.getSourceRib();
        this.montant = event.getMontant();
        this.description = event.getDescription();
        this.date = event.getDate();
        this.type = event.getType();
        this.status = event.getStatus();
    }

    @EventSourcingHandler
    public void on(TransferStatusUpdatedEvent event) {
        this.status = event.getStatus();
    }

    // Simulation de vérification du solde (solde simulé de 10 000 DH)
    private boolean checkAccountBalance(String sourceRib, double montant) {
        double simulatedBalance = 10000.0;
        return sourceRib != null && !sourceRib.isBlank() && simulatedBalance >= montant;
    }
}