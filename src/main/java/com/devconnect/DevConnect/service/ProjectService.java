package com.devconnect.DevConnect.service;
import com.devconnect.DevConnect.dto.project.*;
import java.util.List;
public interface ProjectService {
    List<ProjectResponse> getAllProjects();
    ProjectResponse getProjectById(Long id);
    List<ProjectResponse> getProjectsBySkill(String skill);
    List<ProjectResponse> getProjectsByDeveloperId(Long id);
    ProjectResponse createProject(ProjectRequestDTO request);
    ProjectResponse replaceProject(Long id, ProjectRequestDTO request);
    ProjectResponse updateProject(Long id, UpdateProjectRequestDTO request);
}
