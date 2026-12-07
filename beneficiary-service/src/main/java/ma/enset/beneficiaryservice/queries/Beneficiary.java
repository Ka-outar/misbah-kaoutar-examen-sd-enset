package ma.enset.beneficiaryservice.queries;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.beneficiaryservice.enums.PersonType;

@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Beneficiary {
    @Id
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    @Enumerated(EnumType.STRING)
    private PersonType type;
}