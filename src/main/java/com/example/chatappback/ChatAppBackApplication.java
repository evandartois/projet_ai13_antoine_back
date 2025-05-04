package com.example.chatappback;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EntityScan(basePackages = "com.example.chatappback.model")
public class ChatAppBackApplication {
	public static void main(String[] args) {
		SpringApplication.run(ChatAppBackApplication.class,
				args);
	}
}
