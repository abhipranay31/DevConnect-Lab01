package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.model.*;
import com.devconnect.DevConnect.repository.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository repo;
    private final DeveloperRepository related;

    public ProjectServiceImpl(ProjectRepository repo, DeveloperRepository related) {
        this.repo = repo;
        this.related = related;
    }

    private Project require(Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    @Override
    public List<ProjectResponseDTO> list() {
        return repo.findAll().stream().map(this::response).toList();
    }

    @Override
    public ProjectResponseDTO get(Long id) {
        return response(require(id));
    }

    @Override
    public List<ProjectResponseDTO> search(String skill) {
        return repo.bySkill(skill.trim()).stream().map(this::response).toList();
    }

    @Override
    public ProjectResponseDTO create(CreateProjectRequestDTO request) {
        Project entity = new Project();
        entity.setTitle(request.title());
        entity.setDescription(request.description());
        entity.setStatus(request.status());
        entity.setOwner(developer(request.ownerId()));
        setMembers(entity, request.memberIds());
        return save(entity);
    }

    @Override
    public ProjectResponseDTO replace(Long id, UpdateProjectRequestDTO request) {
        Project entity = require(id);
        entity.setTitle(request.title());
        entity.setDescription(request.description());
        entity.setStatus(request.status());
        entity.setOwner(developer(request.ownerId()));
        setMembers(entity, request.memberIds());
        return save(entity);
    }

    @Override
    public ProjectResponseDTO patch(Long id, PatchProjectRequestDTO request) {
        Project entity = require(id);
        if (request.title() != null) entity.setTitle(request.title());
        if (request.description() != null) entity.setDescription(request.description());
        if (request.status() != null) entity.setStatus(request.status());
        if (request.ownerId() != null) entity.setOwner(developer(request.ownerId()));
        if (request.memberIds() != null) setMembers(entity, request.memberIds());
        return save(entity);
    }

    @Override
    public List<ProjectResponseDTO> byDeveloper(Long id) {
        developer(id);
        return repo.byDeveloper(id).stream().map(this::response).toList();
    }

    private Developer developer(Long id) {
        if (id == null) throw new ResponseStatusException(BAD_REQUEST);
        return related.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }

    private void setMembers(Project p, List<Long> ids) {
        Set<Long> pending = new LinkedHashSet<>();
        if (ids != null) {
            for (Long id : ids) {
                if (id == null) throw new ResponseStatusException(BAD_REQUEST);
                if (!pending.add(id)) throw new ResponseStatusException(CONFLICT);
            }
        }
        p.getMembers().removeIf(m -> !pending.remove(m.getDeveloper().getDeveloperId()));
        for (Long id : pending) {
            ProjectMember member = new ProjectMember();
            member.setProject(p);
            member.setDeveloper(developer(id));
            member.setMemberRole(MemberRole.CONTRIBUTOR);
            p.getMembers().add(member);
        }
    }

    private ProjectResponseDTO save(Project p) {
        if (p.getTitle() == null || p.getTitle().isBlank() || p.getDescription() == null ||
                p.getDescription().isBlank() || p.getStatus() == null)
            throw new ResponseStatusException(BAD_REQUEST);
        return response(repo.saveAndFlush(p));
    }

    private ProjectResponseDTO response(Project p) {
        return new ProjectResponseDTO(p.getProjectId(), p.getTitle(), p.getDescription(),
                p.getStatus(), p.getOwner().getDeveloperId(), p.getMembers().stream()
                .map(m -> m.getDeveloper().getDeveloperId()).sorted().toList(),
                p.getCreatedAt(), p.getUpdatedAt());
    }
}
