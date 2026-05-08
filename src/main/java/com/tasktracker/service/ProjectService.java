package com.tasktracker.service;

import com.tasktracker.dto.request.ProjectRequest;
import com.tasktracker.dto.response.ProjectResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProjectService {
    ProjectResponse createProject(ProjectRequest request);
    Page<ProjectResponse> getAllProjects(Pageable pageable);
    ProjectResponse getProjectById(Long id);
    ProjectResponse updateProject(Long id, ProjectRequest request);
    void deleteProject(Long id);
}
