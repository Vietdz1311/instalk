package com.instalk.backend.service;

import jakarta.annotation.PostConstruct;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Service
public class GeminiService {

  private final RestTemplate restTemplate = new RestTemplate();
  private final JsonMapper jsonMapper = JsonMapper.builder().build();

  @Value("${gemini.api.url}")
  private String apiUrl;

  @Value("${gemini.api.key}")
  private String apiKey;

  @PostConstruct
  public void checkKey() {
    System.out.println(">>> GEMINI KEY = [" + apiKey + "], length = " + (apiKey != null ? apiKey.length() : 0));
  }

  public String askGemini(String question) {
    try {
      String url = apiUrl;

      Map<String, Object> body =
              Map.of(
                      "contents", new Object[] {Map.of("parts", new Object[] {Map.of("text", question)})});

      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(MediaType.APPLICATION_JSON);
      headers.set("x-goog-api-key", apiKey);

      String response =
              restTemplate.postForObject(url, new HttpEntity<>(body, headers), String.class);

      JsonNode root = jsonMapper.readTree(response);
      return root.path("candidates")
              .get(0)
              .path("content")
              .path("parts")
              .get(0)
              .path("text")
              .asText();
    } catch (Exception e) {
      e.printStackTrace();
      return "Xin lỗi, mình đang gặp sự cố khi trả lời. Thử lại sau nhé!";
    }
  }
}