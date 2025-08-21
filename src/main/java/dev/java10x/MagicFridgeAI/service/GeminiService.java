package dev.java10x.MagicFridgeAI.service;

import dev.java10x.MagicFridgeAI.model.FoodItem;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class GeminiService {
    private final WebClient webClient;
    private final String geminiUrl = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent";
    private final String apiKey = System.getenv("API_KEY");


    public GeminiService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl(geminiUrl).build();
    }

    public Mono<String> generateRecipe(List<FoodItem> foodItems) {
        String alimentos = foodItems.stream()
                .map(
                        item -> String.format("%s- Quantidade: %d, Validade: %s",
                                item.getNome(), item.getQuantidade(), item.getValidade()))
                .collect(Collectors.joining("\n"));

        String userPrompt = "Me sugira uma receita simples com os ingredientes a seguir ingredientes "+ alimentos;
        String fullPrompt = "Você é um chef de cozinha virtual. Seu objetivo é criar receitas claras e fáceis de seguir. " + userPrompt;

        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", fullPrompt)
                        ))
                )
        );

        return webClient.post()
                .uri("")
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .header("x-goog-api-key", apiKey)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .map(response -> {
                  var candidates = (List<Map<String, Object>>) response.get("candidates");
                  if (candidates != null && !candidates.isEmpty()) {
                    var content = (Map<String, Object>) candidates.get(0).get("content");
                    var parts = (List<Map<String, Object>>) content.get("parts");
                    if (parts != null && !parts.isEmpty()) {
                      return parts.get(0).get("text").toString();
                    }
                  }
                  return "Nenhuma receita foi gerada na resposta da API.";
                });
    }
}
/*
* curl "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent" \
  -H 'Content-Type: application/json' \
  -H 'X-goog-api-key: GEMINI_API_KEY' \
  -X POST \
  -d '{
    "contents": [
      {
        "parts": [
          {
            "text": "Explain how AI works in a few words"
          }
        ]
      }
    ]
  }'
*
*
*
* */