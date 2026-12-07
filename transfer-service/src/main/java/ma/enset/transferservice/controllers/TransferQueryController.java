package ma.enset.transferservice.controllers;

import lombok.AllArgsConstructor;
import ma.enset.transferservice.queries.Transfer;
import ma.enset.transferservice.queries.TransferRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/queries/transfers")
@AllArgsConstructor
public class TransferQueryController {
    private final TransferRepository repository;

    @GetMapping
    public List<Transfer> getAllTransfers() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Transfer getTransferById(@PathVariable String id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Virement introuvable"));
    }

    @GetMapping("/beneficiary/{beneficiaryId}")
    public List<Transfer> getTransfersByBeneficiary(@PathVariable String beneficiaryId) {
        return repository.findByBeneficiaryId(beneficiaryId);
    }
}