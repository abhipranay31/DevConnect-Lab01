package com.devconnect.DevConnect;

import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class SkillCatalog implements CommandLineRunner {
    private final SkillRepository skills;

    public SkillCatalog(SkillRepository skills) { this.skills = skills; }

    public void run(String... args) {
        for (String name : List.of("Java", "Spring Boot", "SQL", "Python", "React")) {
            if (skills.findByNameIgnoreCase(name).isEmpty()) skills.save(new Skill(name, "Technology"));
        }
    }

}
