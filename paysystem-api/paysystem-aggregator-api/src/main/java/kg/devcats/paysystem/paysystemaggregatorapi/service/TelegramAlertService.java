package kg.devcats.paysystem.paysystemaggregatorapi.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class TelegramAlertService {

    private final WebClient webClient;
    private final boolean enabled;
    private final String token;
    private final String chatId;


    public TelegramAlertService(
            WebClient.Builder builder,
            @Value("${alerting.telegram.enabled:true}") boolean enabled,
            @Value("${alerting.telegram.token}") String token,
            @Value("${alerting.telegram.chat-id}") String chatId
    ) {
        this.enabled = enabled;
        this.token = token;
        this.chatId = chatId;
        this.webClient = builder.baseUrl("https://api.telegram.org").build();
    }

    public Mono<Void> send(String text) {
        if (!enabled) return Mono.empty();

        return webClient.post()
                .uri("/bot{token}/sendMessage", token)
                .bodyValue(new SendMessageRequest(chatId, text))
                .retrieve()
                .bodyToMono(String.class)
                .then();
    }

    private record SendMessageRequest(String chat_id, String text) {}
}