package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.*;
import java.util.List;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {
    private final DeveloperService service;

    public DeveloperController(DeveloperService service) {
        this.service = service;
    }

    @GetMapping
    public List<DeveloperResponseDTO> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public DeveloperResponseDTO get(@PathVariable("id") Long id) {
        return service.get(id);
    }

    @GetMapping("/search")
    public List<DeveloperResponseDTO> search(@RequestParam("skill") String skill) {
        return service.search(skill);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeveloperResponseDTO create(@RequestBody CreateDeveloperRequestDTO request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public DeveloperResponseDTO replace(@PathVariable("id") Long id, @RequestBody UpdateDeveloperRequestDTO request) {
        return service.replace(id, request);
    }

    @PatchMapping("/{id}")
    public DeveloperResponseDTO patch(@PathVariable("id") Long id, @RequestBody PatchDeveloperRequestDTO request) {
        return service.patch(id, request);
    }
}
