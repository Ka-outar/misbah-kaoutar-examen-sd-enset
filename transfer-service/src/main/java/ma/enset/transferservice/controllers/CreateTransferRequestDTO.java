package ma.enset.transferservice.controllers;

import lombok.Data;
import ma.enset.transferservice.enums.TransferType;

@Data
public class CreateTransferRequestDTO {
    private String beneficiaryId;
    private String sourceRib;
    private double montant;
    private String description;
    private TransferType type;
}