package ma.enset.chatbotservice.controllers;

import ma.enset.chatbotservice.tools.BankingMcpTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chat")
public class ChatBotController {

    private final ChatClient chatClient;

    public ChatBotController(ChatClient.Builder builder, BankingMcpTools bankingMcpTools) {
        this.chatClient = builder
                .defaultSystem("Tu es un assistant bancaire intelligent. Utilise les outils disponibles pour répondre aux questions sur les bénéficiaires et les virements en français.")
                .defaultTools(bankingMcpTools)
                .build();
    }

    @GetMapping
    public String ask(@RequestParam(defaultValue = "Liste tous les bénéficiaires et leurs virements") String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }
}