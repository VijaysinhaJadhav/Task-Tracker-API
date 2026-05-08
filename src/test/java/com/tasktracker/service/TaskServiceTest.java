package com.tasktracker.service;

import com.tasktracker.dto.request.TaskRequest;
import com.tasktracker.dto.response.TaskResponse;
import com.tasktracker.entity.Project;
import com.tasktracker.entity.Task;
import com.tasktracker.entity.User;
import com.tasktracker.enums.TaskPriority;
import com.tasktracker.enums.TaskStatus;
import com.tasktracker.exception.ResourceNotFoundException;
import com.tasktracker.repository.ProjectRepository;
import com.tasktracker.repository.TaskRepository;
import com.tasktracker.repository.UserRepository;
import com.tasktracker.service.impl.TaskServiceImpl;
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
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;
    @Mock
    private ProjectRepository projectRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    private Project sampleProject;
    private User sampleUser;
    private Task sampleTask;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(taskService, "defaultPriority", "MEDIUM");

        sampleProject = Project.builder().id(1L).name("Alpha").build();
        sampleUser = User.builder().id(2L).name("Dev").email("dev@example.com").build();
        sampleTask = Task.builder()
                .id(10L)
                .title("Fix bug")
                .status(TaskStatus.TODO)
                .priority(TaskPriority.MEDIUM)
                .project(sampleProject)
                .assignee(sampleUser)
                .dueDate(LocalDate.now().plusDays(3))
                .build();
    }

    @Test
    @DisplayName("createTask - success with explicit priority")
    void createTask_success_withExplicitPriority() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Fix bug");
        request.setProjectId(1L);
        request.setAssigneeId(2L);
        request.setPriority(TaskPriority.HIGH);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(sampleProject));
        when(userRepository.findById(2L)).thenReturn(Optional.of(sampleUser));
        when(taskRepository.save(any(Task.class))).thenReturn(sampleTask);

        TaskResponse response = taskService.createTask(request);

        assertThat(response.getTitle()).isEqualTo("Fix bug");
        assertThat(response.getProjectId()).isEqualTo(1L);
        assertThat(response.getAssigneeId()).isEqualTo(2L);
    }

    @Test
    @DisplayName("createTask - uses default priority when not provided")
    void createTask_usesDefaultPriority() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Write tests");
        request.setProjectId(1L);
        // no priority set -> should fall back to MEDIUM

        Task savedTask = Task.builder()
                .id(11L)
                .title("Write tests")
                .status(TaskStatus.TODO)
                .priority(TaskPriority.MEDIUM)
                .project(sampleProject)
                .build();

        when(projectRepository.findById(1L)).thenReturn(Optional.of(sampleProject));
        when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

        TaskResponse response = taskService.createTask(request);

        assertThat(response.getPriority()).isEqualTo(TaskPriority.MEDIUM);
    }

    @Test
    @DisplayName("createTask - throws ResourceNotFoundException for missing project")
    void createTask_missingProject() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Task");
        request.setProjectId(99L);

        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.createTask(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("createTask - throws ResourceNotFoundException for missing assignee")
    void createTask_missingAssignee() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Task");
        request.setProjectId(1L);
        request.setAssigneeId(99L);

        when(projectRepository.findById(1L)).thenReturn(Optional.of(sampleProject));
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.createTask(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("getAllTasks - returns filtered page")
    void getAllTasks_returnsPage() {
        Page<Task> taskPage = new PageImpl<>(List.of(sampleTask));
        when(taskRepository.findByFilters(any(), any(), any())).thenReturn(taskPage);

        Page<TaskResponse> result = taskService.getAllTasks(null, null, PageRequest.of(0, 10));

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("Fix bug");
    }

    @Test
    @DisplayName("getTaskById - returns task when found")
    void getTaskById_found() {
        when(taskRepository.findById(10L)).thenReturn(Optional.of(sampleTask));

        TaskResponse response = taskService.getTaskById(10L);

        assertThat(response.getId()).isEqualTo(10L);
        assertThat(response.getAssigneeName()).isEqualTo("Dev");
    }

    @Test
    @DisplayName("getTaskById - throws ResourceNotFoundException when not found")
    void getTaskById_notFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTaskById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("deleteTask - success")
    void deleteTask_success() {
        when(taskRepository.findById(10L)).thenReturn(Optional.of(sampleTask));

        taskService.deleteTask(10L);

        verify(taskRepository).delete(sampleTask);
    }

    @Test
    @DisplayName("getTasksByProject - throws ResourceNotFoundException for unknown project")
    void getTasksByProject_projectNotFound() {
        when(projectRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> taskService.getTasksByProject(99L, PageRequest.of(0, 10)))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
