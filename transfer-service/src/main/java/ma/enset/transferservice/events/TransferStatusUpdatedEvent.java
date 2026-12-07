package ma.enset.transferservice.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.transferservice.enums.TransferStatus;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class TransferStatusUpdatedEvent {
    private String id;
    private TransferStatus status;
}