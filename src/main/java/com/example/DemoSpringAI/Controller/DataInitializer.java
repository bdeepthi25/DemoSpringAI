package com.example.DemoSpringAI.Controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class DataInitializer {

	@Autowired
	private VectorStore vectorStore;
	
	@PostConstruct
	public void initData()
	{
//		TextReader textReader = new TextReader(new ClassPathResource("product_details.txt"));
//		TokenTextSplitter splitter = new TokenTextSplitter(100, 10, 5, 150, false);
// 		List<Document> documents = splitter.split(textReader.get());
//		
// 		vectorStore.add(documents);
		
		
		try 
		{
			Path filePath = new ClassPathResource("product_details.txt").getFile().toPath();
			String content = Files.readString(filePath);
			
			String[] productBlocks = content.split("(?=Title:)");
			
			List<Document> documents = new ArrayList<Document>();
			
			for(String block : productBlocks)
			{
				if(block.trim().isEmpty()) 
					continue;
				Document doc = new Document(block.trim());
				documents.add(doc);
				 System.out.println("----");
				 System.out.println(block);
			}
		
			vectorStore.add(documents);		
		} 
		catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
			
	}
}
