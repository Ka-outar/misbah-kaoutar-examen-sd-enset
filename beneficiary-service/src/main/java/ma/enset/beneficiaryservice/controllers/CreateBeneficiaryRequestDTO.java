package ma.enset.beneficiaryservice.controllers;

import lombok.Data;
import ma.enset.beneficiaryservice.enums.PersonType;

@Data
public class CreateBeneficiaryRequestDTO {
    private String nom;
    private String prenom;
    private String rib;
    private PersonType type;
}