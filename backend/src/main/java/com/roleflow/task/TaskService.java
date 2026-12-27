package com.roleflow.task;

import com.roleflow.common.ApiException;
import com.roleflow.employee.Employee;
import com.roleflow.employee.EmployeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Service
public class TaskService {

    private final TaskRepository tasks;
    private final EmployeeRepository employees;

    public TaskService(TaskRepository tasks, EmployeeRepository employees) {
        this.tasks = tasks;
        this.employees = employees;
    }

    public List<Task> visibleTo(Employee viewer) {
        return viewer.getRole().isManager()
                ? tasks.findTop200ByOrderByDueDateAsc()
                : tasks.findByAssigneeIdOrderByDueDateAsc(viewer.getId());
    }

    public Task add(String title, String assigneeCode, LocalDate dueDate, Priority priority, Employee by) {
        Employee assignee = employees.findByCode(assigneeCode.toUpperCase(Locale.ROOT)).filter(Employee::isActive)
                .orElseThrow(() -> ApiException.notFound("Employee " + assigneeCode));
        return tasks.save(new Task(title.trim(), assignee, by, dueDate, priority));
    }

    /** No save() call is needed: inside a transaction JPA notices the change and writes it by itself. */
    @Transactional
    public void move(Long id, TaskStatus status, Employee by) {
        Task task = tasks.findById(id).orElseThrow(() -> ApiException.notFound("Task"));
        boolean own = task.getAssignee().getId().equals(by.getId());
        if (!own && !by.getRole().isManager()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can move only your own tasks.");
        }
        task.setStatus(status);
    }

    public void delete(Long id) {
        if (!tasks.existsById(id)) {
            throw ApiException.notFound("Task");
        }
        tasks.deleteById(id);
    }
}
