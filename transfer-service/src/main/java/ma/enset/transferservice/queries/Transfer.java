package ma.enset.transferservice.queries;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.transferservice.enums.TransferStatus;
import ma.enset.transferservice.enums.TransferType;

import java.time.LocalDateTime;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Transfer {
    @Id
    private String id;
    private String beneficiaryId;
    private String sourceRib;
    private double montant;
    private String description;
    private LocalDateTime date;
    @Enumerated(EnumType.STRING)
    private TransferType type;
    @Enumerated(EnumType.STRING)
    private TransferStatus status;
}