package com.roleflow.task;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @EntityGraph(attributePaths = {"assignee", "assignedBy"})
    List<Task> findTop200ByOrderByDueDateAsc();

    @EntityGraph(attributePaths = {"assignee", "assignedBy"})
    List<Task> findByAssigneeIdOrderByDueDateAsc(Long assigneeId);

    long countByStatusNot(TaskStatus status);

    long countByAssigneeIdAndStatusNot(Long assigneeId, TaskStatus status);
}
