package com.example.DemoSpringAI.Controller;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
//import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OllamaApiController {

    private final VectorStore vectorStore;

	private  ChatClient chatClient;
	
	ChatMemory chatMemory = MessageWindowChatMemory.builder().build();
	public OllamaApiController(ChatClient.Builder builder, VectorStore vectorStore)
	{
		this.chatClient = builder
				.defaultAdvisors(MessageChatMemoryAdvisor
								.builder(chatMemory)
								.build())
				.build() ;
		this.vectorStore = vectorStore;
	}
	
	@GetMapping("api/{message}")
	public ResponseEntity<String> getAnwer(@PathVariable String message)
	{
		ChatResponse responseFromClient = chatClient
			 	.prompt(message)
				.call()
				.chatResponse();
		System.out.println( responseFromClient.getMetadata().getModel());
		
		String response = responseFromClient.getResult().getOutput().getText();
		return ResponseEntity.ok(response);
	}
	
	
	@PostMapping("api/recommend")
	public String recommend(@RequestParam String type, @RequestParam String year,
			@RequestParam String language )
	{
		
		String tempt = """ 
						I want to watch a {type} movie with good rating,
						looking for movies around the year {year} in the language {language}
						Suggest a movie and tell me the cast and length of the movie
						
						respnse in the format
						1. Movie Name
						2. basic plot
						3. cast
						4.length
						5.IMDB rating
					
						""";
		
		PromptTemplate promptTemplate = new PromptTemplate(tempt);
		Prompt prompt = promptTemplate.create( Map.of( "type", type,"year", year,"language", language));
		
		String response = chatClient.prompt(prompt)
				.call()
				.content();
		return response;
	}
	
	@Autowired
	private EmbeddingModel embeddingModel ;
	
	@PostMapping("api/embedding")
	public float[] embedding(@RequestParam String text)
	{
		return embeddingModel.embed(text);
	}
	
	@PostMapping("api/similarity")
	public double getSimilarity(@RequestParam String text1, @RequestParam String text2)
	{
		float[] embedding1 = embeddingModel.embed(text1);
		float[] embedding2 = embeddingModel.embed(text2);
		
		double dotProduct = 0;
		double norm1 = 0;
		double norm2 = 0;
		
		for(int i=0;i< embedding1.length; i++)
		{
			dotProduct += embedding1[i] * embedding2[i] ;
			norm1 += Math.pow(embedding1[i], 2);
			norm2 += Math.pow(embedding2[i], 2);
			
		}
		
		return dotProduct / ( Math.sqrt(norm1) * Math.sqrt(norm2));
	}
	
	
	@PostMapping("/api/product")
	public List<Document> getProducts(@RequestParam String text)
	{
		 return vectorStore.similaritySearch(SearchRequest.builder().build());
	}
	
	

	@PostMapping("api/ask")
	public String getAnwerUsingRAG(@RequestParam String query)
	{
			return chatClient
					.prompt(query)
					.advisors(new QuestionAnswerAdvisor(vectorStore))
					.call()
					.content();
	}
	
	

	
	
	
}
