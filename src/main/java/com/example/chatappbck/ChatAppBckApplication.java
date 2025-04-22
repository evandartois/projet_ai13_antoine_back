package com.example.chatappbck;

import com.example.chatappbck.model.User;
import com.example.chatappbck.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ChatAppBckApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChatAppBckApplication.class, args);
    }
}
