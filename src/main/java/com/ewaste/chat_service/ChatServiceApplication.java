package com.ewaste.chat_service;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ChatServiceApplication {

	public static void main(String[] args) {

		// Load .env file
		Dotenv dotenv = Dotenv.configure()
				.directory("./")
				.ignoreIfMissing()
				.load();

		// Load environment variables into System properties
		dotenv.entries().forEach(entry ->
				System.setProperty(entry.getKey(), entry.getValue())
		);

		// Debugging
		System.out.println("DATABASE_URL loaded: "
				+ (dotenv.get("DATABASE_URL") != null));

		System.out.println("DB_USERNAME loaded: "
				+ (dotenv.get("DB_USERNAME") != null));
		SpringApplication.run(ChatServiceApplication.class, args);

	}

}
