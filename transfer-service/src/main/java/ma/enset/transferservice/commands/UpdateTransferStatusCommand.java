package ma.enset.transferservice.commands;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.transferservice.enums.TransferStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class UpdateTransferStatusCommand {
    @TargetAggregateIdentifier
    private String id;
    private TransferStatus status;
}