package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SkillService {
    private final SkillRepository skills;

    public SkillService(SkillRepository skills) { this.skills = skills; }

    public record Summary(Long id, String name) {}

    public List<Summary> list() {
        return skills.findAll().stream().map(s -> new Summary(s.getSkillId(), s.getName())).toList();
    }
}
