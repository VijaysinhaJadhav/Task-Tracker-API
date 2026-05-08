package com.tasktracker.repository;

import com.tasktracker.entity.Task;
import com.tasktracker.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findByProjectId(Long projectId, Pageable pageable);

    Page<Task> findByStatus(TaskStatus status, Pageable pageable);

    @Query("SELECT t FROM Task t WHERE (:projectId IS NULL OR t.project.id = :projectId) AND (:status IS NULL OR t.status = :status)")
    Page<Task> findByFilters(@Param("projectId") Long projectId,
                             @Param("status") TaskStatus status,
                             Pageable pageable);
}
