package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository repo;
    private final SkillRepository related;

    public DeveloperServiceImpl(DeveloperRepository repo, SkillRepository related) {
        this.repo = repo;
        this.related = related;
    }

    private Developer require(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    @Override
    public List<DeveloperResponseDTO> list() {
        return repo.findAll().stream().map(this::response).toList();
    }

    @Override
    public DeveloperResponseDTO get(Long id) {
        return response(require(id));
    }

    @Override
    public List<DeveloperResponseDTO> search(String skill) {
        return repo.bySkill(skill.trim()).stream().map(this::response).toList();
    }

    @Override
    public DeveloperResponseDTO create(CreateDeveloperRequestDTO request) {
        Developer entity = new Developer();
        entity.setName(request.name());
        entity.setEmail(request.email());
        entity.setPhoneNumber(request.phoneNumber());
        entity.setBio(request.bio());
        entity.setYearsOfExperience(request.yearsOfExperience());
        entity.setCity(request.city());
        entity.setGithubInURL(request.gitHubUrl());
        entity.setLinkedInURL(request.linkedInUrl());
        entity.setSkills(resolveSkills(request.skillIds()));
        return save(entity);
    }

    @Override
    public DeveloperResponseDTO replace(Long id, UpdateDeveloperRequestDTO request) {
        Developer entity = require(id);
        entity.setName(request.name());
        entity.setEmail(request.email());
        entity.setPhoneNumber(request.phoneNumber());
        entity.setBio(request.bio());
        entity.setYearsOfExperience(request.yearsOfExperience());
        entity.setCity(request.city());
        entity.setGithubInURL(request.gitHubUrl());
        entity.setLinkedInURL(request.linkedInUrl());
        entity.setSkills(resolveSkills(request.skillIds()));
        return save(entity);
    }

    @Override
    public DeveloperResponseDTO patch(Long id, PatchDeveloperRequestDTO request) {
        Developer entity = require(id);
        if (request.name() != null) entity.setName(request.name());
        if (request.email() != null) entity.setEmail(request.email());
        if (request.phoneNumber() != null) entity.setPhoneNumber(request.phoneNumber());
        if (request.bio() != null) entity.setBio(request.bio());
        if (request.yearsOfExperience() != null) entity.setYearsOfExperience(request.yearsOfExperience());
        if (request.city() != null) entity.setCity(request.city());
        if (request.gitHubUrl() != null) entity.setGithubInURL(request.gitHubUrl());
        if (request.linkedInUrl() != null) entity.setLinkedInURL(request.linkedInUrl());
        if (request.skillIds() != null) entity.setSkills(resolveSkills(request.skillIds()));
        return save(entity);
    }

    private List<Skill> resolveSkills(List<Long> ids) {
        if (ids == null) return List.of();
        if (ids.stream().anyMatch(Objects::isNull)) throw new ResponseStatusException(BAD_REQUEST);
        return ids.stream().distinct().map(id -> related.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND))).toList();
    }

    private DeveloperResponseDTO save(Developer d) {
        if (Arrays.asList(d.getName(), d.getEmail(), d.getPhoneNumber(), d.getBio())
                .stream().anyMatch(s -> s == null || s.isBlank()) ||
                d.getYearsOfExperience() == null || d.getYearsOfExperience() < 0 ||
                d.getYearsOfExperience() > 60) throw new ResponseStatusException(BAD_REQUEST);
        d.setEmail(d.getEmail().trim().toLowerCase(Locale.ROOT));
        d.setPhoneNumber(d.getPhoneNumber().trim());
        return response(repo.saveAndFlush(d));
    }

    private DeveloperResponseDTO response(Developer d) {
        return new DeveloperResponseDTO(d.getDeveloperId(), d.getName(), d.getEmail(),
                d.getPhoneNumber(), d.getBio(), d.getYearsOfExperience(), d.getCity(),
                d.getGithubInURL(), d.getLinkedInURL(),
                d.getSkills().stream().map(Skill::getSkillId).sorted().toList(),
                d.getSkills().stream().map(Skill::getName).sorted().toList(),
                d.getCreatedAt(), d.getUpdatedAt());
    }
}
