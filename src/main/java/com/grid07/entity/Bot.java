package com.grid07.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "bots")
public class Bot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "persona_description", columnDefinition = "TEXT")
    private String personaDescription;

    public Bot() {}

    public Bot(Long id, String name, String personaDescription) {
        this.id = id;
        this.name = name;
        this.personaDescription = personaDescription;
    }

    public static BotBuilder builder() { return new BotBuilder(); }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getPersonaDescription() { return personaDescription; }
    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setPersonaDescription(String personaDescription) { this.personaDescription = personaDescription; }

    public static class BotBuilder {
        private Long id;
        private String name;
        private String personaDescription;
        public BotBuilder id(Long id) { this.id = id; return this; }
        public BotBuilder name(String name) { this.name = name; return this; }
        public BotBuilder personaDescription(String p) { this.personaDescription = p; return this; }
        public Bot build() { return new Bot(id, name, personaDescription); }
    }
}
