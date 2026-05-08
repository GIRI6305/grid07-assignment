package com.grid07.controller;

import com.grid07.entity.Bot;
import com.grid07.entity.User;
import com.grid07.repository.BotRepository;
import com.grid07.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/seed")
public class SeedController {

    private final UserRepository userRepository;
    private final BotRepository botRepository;

    public SeedController(UserRepository userRepository, BotRepository botRepository) {
        this.userRepository = userRepository;
        this.botRepository = botRepository;
    }

    @PostMapping("/user")
    public ResponseEntity<?> createUser(@RequestBody Map<String, Object> body) {
        User user = User.builder()
            .username((String) body.get("username"))
            .isPremium(Boolean.TRUE.equals(body.get("isPremium")))
            .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(userRepository.save(user));
    }

    @PostMapping("/bot")
    public ResponseEntity<?> createBot(@RequestBody Map<String, Object> body) {
        Bot bot = Bot.builder()
            .name((String) body.get("name"))
            .personaDescription((String) body.get("personaDescription"))
            .build();
        return ResponseEntity.status(HttpStatus.CREATED).body(botRepository.save(bot));
    }

    @GetMapping("/users")
    public ResponseEntity<?> listUsers() { return ResponseEntity.ok(userRepository.findAll()); }

    @GetMapping("/bots")
    public ResponseEntity<?> listBots() { return ResponseEntity.ok(botRepository.findAll()); }
}
