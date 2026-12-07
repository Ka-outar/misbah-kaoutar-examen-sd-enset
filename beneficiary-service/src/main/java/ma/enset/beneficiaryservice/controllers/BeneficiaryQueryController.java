package ma.enset.beneficiaryservice.controllers;

import lombok.AllArgsConstructor;
import ma.enset.beneficiaryservice.queries.Beneficiary;
import ma.enset.beneficiaryservice.queries.BeneficiaryRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/queries/beneficiaries")
@AllArgsConstructor
public class BeneficiaryQueryController {
    private final BeneficiaryRepository repository;

    @GetMapping
    public List<Beneficiary> getAllBeneficiaries() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Beneficiary getBeneficiaryById(@PathVariable String id) {
        return repository.findById(id).orElseThrow(() -> new RuntimeException("Bénéficiaire introuvable"));
    }
}