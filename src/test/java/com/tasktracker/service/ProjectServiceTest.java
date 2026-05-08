package com.tasktracker.service;

import com.tasktracker.dto.request.ProjectRequest;
import com.tasktracker.dto.response.ProjectResponse;
import com.tasktracker.entity.Project;
import com.tasktracker.exception.DuplicateResourceException;
import com.tasktracker.exception.ResourceNotFoundException;
import com.tasktracker.repository.ProjectRepository;
import com.tasktracker.service.impl.ProjectServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @InjectMocks
    private ProjectServiceImpl projectService;

    private Project sampleProject;

    @BeforeEach
    void setUp() {
        sampleProject = Project.builder()
                .id(1L)
                .name("Test Project")
                .description("A test project")
                .build();
        // Simulate @PrePersist
        try {
            var field = Project.class.getDeclaredField("createdAt");
            field.setAccessible(true);
            field.set(sampleProject, LocalDateTime.now());
        } catch (Exception ignored) {}
    }

    @Test
    @DisplayName("createProject - success")
    void createProject_success() {
        ProjectRequest request = new ProjectRequest();
        request.setName("Test Project");
        request.setDescription("A test project");

        when(projectRepository.existsByName("Test Project")).thenReturn(false);
        when(projectRepository.save(any(Project.class))).thenReturn(sampleProject);

        ProjectResponse response = projectService.createProject(request);

        assertThat(response).isNotNull();
        assertThat(response.getName()).isEqualTo("Test Project");
        assertThat(response.getDescription()).isEqualTo("A test project");
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    @DisplayName("createProject - throws DuplicateResourceException when name exists")
    void createProject_duplicateName_throwsException() {
        ProjectRequest request = new ProjectRequest();
        request.setName("Test Project");

        when(projectRepository.existsByName("Test Project")).thenReturn(true);

        assertThatThrownBy(() -> projectService.createProject(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Test Project");

        verify(projectRepository, never()).save(any());
    }

    @Test
    @DisplayName("getAllProjects - returns page of projects")
    void getAllProjects_returnsPage() {
        Page<Project> projectPage = new PageImpl<>(List.of(sampleProject));
        when(projectRepository.findAll(any(PageRequest.class))).thenReturn(projectPage);

        Page<ProjectResponse> result = projectService.getAllProjects(PageRequest.of(0, 10));

        assertThat(result).isNotNull();
        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getName()).isEqualTo("Test Project");
    }

    @Test
    @DisplayName("getProjectById - returns project when found")
    void getProjectById_found() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(sampleProject));

        ProjectResponse response = projectService.getProjectById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("Test Project");
    }

    @Test
    @DisplayName("getProjectById - throws ResourceNotFoundException when not found")
    void getProjectById_notFound() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.getProjectById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("updateProject - success")
    void updateProject_success() {
        ProjectRequest request = new ProjectRequest();
        request.setName("Updated Project");
        request.setDescription("Updated description");

        when(projectRepository.findById(1L)).thenReturn(Optional.of(sampleProject));
        when(projectRepository.existsByName("Updated Project")).thenReturn(false);
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjectResponse response = projectService.updateProject(1L, request);

        assertThat(response.getName()).isEqualTo("Updated Project");
        assertThat(response.getDescription()).isEqualTo("Updated description");
    }

    @Test
    @DisplayName("deleteProject - success")
    void deleteProject_success() {
        when(projectRepository.findById(1L)).thenReturn(Optional.of(sampleProject));

        projectService.deleteProject(1L);

        verify(projectRepository).delete(sampleProject);
    }

    @Test
    @DisplayName("deleteProject - throws ResourceNotFoundException when not found")
    void deleteProject_notFound() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.deleteProject(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
