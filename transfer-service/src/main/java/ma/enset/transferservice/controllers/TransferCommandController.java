package ma.enset.transferservice.controllers;

import lombok.AllArgsConstructor;
import ma.enset.transferservice.commands.CreateTransferCommand;
import ma.enset.transferservice.commands.UpdateTransferStatusCommand;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands/transfers")
@AllArgsConstructor
public class TransferCommandController {
    private final CommandGateway commandGateway;

    @PostMapping("/create")
    public CompletableFuture<ResponseEntity<String>> createTransfer(@RequestBody CreateTransferRequestDTO request) {
        String id = UUID.randomUUID().toString();
        return commandGateway.<String>send(new CreateTransferCommand(
                        id,
                        request.getBeneficiaryId(),
                        request.getSourceRib(),
                        request.getMontant(),
                        request.getDescription(),
                        request.getType()
                )).thenApply(ResponseEntity::ok)
                .exceptionally(ex -> ResponseEntity.badRequest().body(ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage()));
    }

    @PutMapping("/{id}/status")
    public CompletableFuture<ResponseEntity<String>> updateStatus(
            @PathVariable String id,
            @RequestBody UpdateTransferStatusRequestDTO request) {
        return commandGateway.<String>send(new UpdateTransferStatusCommand(id, request.getStatus()))
                .thenApply(res -> ResponseEntity.ok("Statut mis à jour vers " + request.getStatus()))
                .exceptionally(ex -> ResponseEntity.badRequest().body(ex.getCause() != null ? ex.getCause().getMessage() : ex.getMessage()));
    }
}