package com.example.DemoSpringAI.Controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
public class EmbeddingController {

	@Value("${spring.ai.ollama.base-url}")
	private String ollamaBaseUrl;
	
	@GetMapping("/embed")
	public ResponseEntity<?> getEmbedding(@RequestParam String text)
	{
		try {
			RestTemplate restTemplate = new RestTemplate();
			String url = ollamaBaseUrl + "/api/embeddings";
			Map<String, Object> requestBody = Map.of(
					"model" , "nomic-embed-text",
					"prompt",text
					);
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			
			HttpEntity<Map<String, Object>> request= new HttpEntity<>(requestBody, headers);
			ResponseEntity<Map> response= restTemplate.postForEntity(url,  request, Map.class);
			return ResponseEntity.ok(response.getBody());
		}
		catch(Exception e)
		{
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(Map.of("error", e.getMessage()));
		}
	}
}
