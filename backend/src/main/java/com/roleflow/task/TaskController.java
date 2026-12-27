package com.roleflow.task;

import com.roleflow.employee.CurrentEmployee;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    public record TaskView(Long id, String title, String assigneeCode, String assigneeName, String assignedBy,
                           LocalDate dueDate, Priority priority, TaskStatus status) {
        static TaskView of(Task t) {
            return new TaskView(t.getId(), t.getTitle(), t.getAssignee().getCode(), t.getAssignee().getName(),
                    t.getAssignedBy().getName(), t.getDueDate(), t.getPriority(), t.getStatus());
        }
    }

    public record AddRequest(@NotBlank @Size(max = 120) String title, @NotBlank @Size(max = 20) String assigneeCode,
                             @NotNull LocalDate dueDate, @NotNull Priority priority) {
    }

    public record MoveRequest(@NotNull TaskStatus status) {
    }

    private final TaskService service;
    private final CurrentEmployee current;

    public TaskController(TaskService service, CurrentEmployee current) {
        this.service = service;
        this.current = current;
    }

    @GetMapping
    public List<TaskView> list(Authentication login) {
        return service.visibleTo(current.from(login)).stream().map(TaskView::of).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskView add(@Valid @RequestBody AddRequest r, Authentication login) {
        return TaskView.of(service.add(r.title(), r.assigneeCode(), r.dueDate(), r.priority(), current.from(login)));
    }

    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void move(@PathVariable("id") Long id, @Valid @RequestBody MoveRequest request, Authentication login) {
        service.move(id, request.status(), current.from(login));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id, Authentication login) {
        current.from(login);
        service.delete(id);
    }
}
