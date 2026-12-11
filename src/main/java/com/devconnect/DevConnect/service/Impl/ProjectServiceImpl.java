package com.devconnect.DevConnect.service.Impl;
import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.*;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository repository;
    private final DeveloperRepository developers;
    private final SkillResolver skills;
    public ProjectServiceImpl(ProjectRepository repository, DeveloperRepository developers, SkillResolver skills) {
        this.repository = repository;
        this.developers = developers;
        this.skills = skills;
    }
    private Project find(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
    }
    private ProjectResponse response(Project p) {
        return new ProjectResponse(p.getProjectId(), p.getProjectTitle(), p.getDescription(),
            p.getOwner().getDeveloperId(), p.getGithubUrl(), SkillResolver.ids(p.getTechStack()), p.getCreatedAt());
    }
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() { return repository.findAll().stream().map(this::response).toList(); }
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(Long id) { return response(find(id)); }
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsBySkill(String skill) { return repository.getProjectsBySkill(skill).stream().map(this::response).toList(); }
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsByDeveloperId(Long id) {
        if (!developers.existsById(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        return repository.getProjectsByDeveloperId(id).stream().map(this::response).toList();
    }
    public ProjectResponse createProject(ProjectRequestDTO r) { return apply(new Project(), r); }
    public ProjectResponse replaceProject(Long id, ProjectRequestDTO r) { return apply(find(id), r); }
    public ProjectResponse updateProject(Long id, UpdateProjectRequestDTO r) {
        Project p = find(id);
        return apply(p, new ProjectRequestDTO(
            r.projectTitle() == null ? p.getProjectTitle() : r.projectTitle(),
            r.description() == null ? p.getDescription() : r.description(),
            r.ownerId() == null ? p.getOwner().getDeveloperId() : r.ownerId(),
            r.githubUrl() == null ? p.getGithubUrl() : r.githubUrl(),
            r.skillIds() == null ? SkillResolver.ids(p.getTechStack()) : r.skillIds()));
    }
    private ProjectResponse apply(Project p, ProjectRequestDTO r) {
        SkillResolver.required(r.projectTitle(), "projectTitle");
        SkillResolver.required(r.description(), "description");
        if (r.ownerId() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        var owner = developers.findById(r.ownerId()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found"));
        var resolved = skills.resolve(r.skillIds());
        p.setProjectTitle(r.projectTitle());
        p.setDescription(r.description());
        p.setOwner(owner);
        p.setGithubUrl(r.githubUrl());
        p.setTechStack(resolved);
        return response(repository.saveAndFlush(p));
    }
}
