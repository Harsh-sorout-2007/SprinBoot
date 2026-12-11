package com.devconnect.DevConnect.controller;
import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectService service;
    public ProjectController(ProjectService service) { this.service = service; }
    @GetMapping
    public List<ProjectResponse> getAll() { return service.getAllProjects(); }
    @GetMapping("/{id}")
    public ProjectResponse getById(@PathVariable Long id) { return service.getProjectById(id); }
    @GetMapping("/search")
    public List<ProjectResponse> search(@RequestParam String skill) { return service.getProjectsBySkill(skill); }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse create(@RequestBody ProjectRequestDTO request) { return service.createProject(request); }
    @PutMapping("/{id}")
    public ProjectResponse replace(@PathVariable Long id, @RequestBody ProjectRequestDTO request) { return service.replaceProject(id, request); }
    @PatchMapping("/{id}")
    public ProjectResponse update(@PathVariable Long id, @RequestBody UpdateProjectRequestDTO request) { return service.updateProject(id, request); }

    @GetMapping("/developers/{id}")
    public List<ProjectResponse> getProjectsByDeveloperId(@PathVariable Long id) {
        return service.getProjectsByDeveloperId(id);
    }

}
