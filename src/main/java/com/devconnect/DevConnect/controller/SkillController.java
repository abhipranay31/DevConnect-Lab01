package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.service.SkillService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
public class SkillController {
    private final SkillService service;

    public SkillController(SkillService service) { this.service = service; }

    @GetMapping("/api/v1/skills")
    public List<SkillService.Summary> list() { return service.list(); }
}
