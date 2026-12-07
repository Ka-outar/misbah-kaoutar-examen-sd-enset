package ma.enset.transferservice.controllers;

import lombok.Data;
import ma.enset.transferservice.enums.TransferStatus;

@Data
public class UpdateTransferStatusRequestDTO {
    private TransferStatus status;
}