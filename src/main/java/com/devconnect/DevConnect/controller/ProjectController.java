package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.*;
import java.util.List;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectService service;

    public ProjectController(ProjectService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProjectResponseDTO> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public ProjectResponseDTO get(@PathVariable("id") Long id) {
        return service.get(id);
    }

    @GetMapping("/search")
    public List<ProjectResponseDTO> search(@RequestParam("skill") String skill) {
        return service.search(skill);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponseDTO create(@RequestBody CreateProjectRequestDTO request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public ProjectResponseDTO replace(@PathVariable("id") Long id, @RequestBody UpdateProjectRequestDTO request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public ProjectResponseDTO patch(@PathVariable("id") Long id, @RequestBody PatchProjectRequestDTO request) {
        return service.patch(id, request);
    }

    @GetMapping("/developer/{id}")
    public List<ProjectResponseDTO> byDeveloper(@PathVariable("id") Long id) {
        return service.byDeveloper(id);
    }
}
