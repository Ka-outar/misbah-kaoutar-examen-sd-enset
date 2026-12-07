package ma.enset.chatbotservice.tools;

import lombok.AllArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@AllArgsConstructor
public class BankingMcpTools {

    private final RestTemplate restTemplate;

    @Tool(description = "Récupère la liste de tous les bénéficiaires enregistrés dans la banque")
    public String getAllBeneficiaries() {
        return restTemplate.getForObject("http://BENEFICIARY-SERVICE/queries/beneficiaries", String.class);
    }

    @Tool(description = "Récupère les détails d'un bénéficiaire à partir de son identifiant ID")
    public String getBeneficiaryById(String id) {
        return restTemplate.getForObject("http://BENEFICIARY-SERVICE/queries/beneficiaries/" + id, String.class);
    }

    @Tool(description = "Récupère la liste de tous les virements bancaires effectués ou en attente")
    public String getAllTransfers() {
        return restTemplate.getForObject("http://TRANSFER-SERVICE/queries/transfers", String.class);
    }

    @Tool(description = "Récupère les virements associés à un bénéficiaire donné via son ID")
    public String getTransfersByBeneficiary(String beneficiaryId) {
        return restTemplate.getForObject("http://TRANSFER-SERVICE/queries/transfers/beneficiary/" + beneficiaryId, String.class);
    }
}