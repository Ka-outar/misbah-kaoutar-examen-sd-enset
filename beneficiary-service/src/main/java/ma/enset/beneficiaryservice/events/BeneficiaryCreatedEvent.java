package ma.enset.beneficiaryservice.events;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.enset.beneficiaryservice.enums.PersonType;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class BeneficiaryCreatedEvent {
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private PersonType type;
}