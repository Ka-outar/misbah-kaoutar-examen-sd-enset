package ma.enset.beneficiaryservice.controllers;

import lombok.AllArgsConstructor;
import ma.enset.beneficiaryservice.commands.CreateBeneficiaryCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/beneficiaries")
@AllArgsConstructor
public class BeneficiaryCommandController {
    private final CommandGateway commandGateway;

    @PostMapping("/create")
    public CompletableFuture<ResponseEntity<String>> createBeneficiary(@RequestBody CreateBeneficiaryRequestDTO request) {
        String id = UUID.randomUUID().toString();
        return commandGateway.<String>send(new CreateBeneficiaryCommand(
                        id,
                        request.getNom(),
                        request.getPrenom(),
                        request.getRib(),
                        request.getType()
                )).thenApply(ResponseEntity::ok)
                .exceptionally(ex -> ResponseEntity.badRequest().body(ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage()));
    }
}