package com.tawhid.taskpilotai.todo.service;

import com.tawhid.taskpilotai.auth.entity.User;
import com.tawhid.taskpilotai.auth.repository.UserRepository;
import com.tawhid.taskpilotai.todo.dto.TaskRequest;
import com.tawhid.taskpilotai.todo.dto.TaskResponse;
import com.tawhid.taskpilotai.todo.entity.Task;
import com.tawhid.taskpilotai.todo.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskResponse createTask(Long userId, TaskRequest request){
        User user = userRepository.findById(userId).
                orElseThrow(()-> new RuntimeException("User not found"));

        Task task = new Task();
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setDueDate(request.dueDate());
        task.setStatus(request.status());
        task.setUser(user);

        taskRepository.save(task);
        return new TaskResponse(task.getId(), task.getTitle(),
                task.getDescription(), task.getStatus(),task.getDueDate(), task.getCreatedAt(), task.getUpdatedAt());
    }

    public List<TaskResponse> getTasks(Long userId){
        return taskRepository.findByUserId(userId).stream()
                .map(task -> new TaskResponse(task.getId(),task.getTitle(),
                        task.getDescription(), task.getStatus(),task.getDueDate(),task.getCreatedAt(),task.getUpdatedAt())).toList();
    }

    public TaskResponse updateTask(Long userId, Long taskId, TaskRequest request){
        Task task = taskRepository.findById(taskId)
                .filter(t->t.getUser().getId().equals(userId))
                .orElseThrow(()-> new RuntimeException("Task not found"));

        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setDueDate(request.dueDate());
        task.setStatus(request.status());
        taskRepository.save(task);

        return new TaskResponse(task.getId(),task.getTitle(),task.getDescription(),
                task.getStatus(),task.getDueDate(),task.getCreatedAt(),task.getUpdatedAt());
    }


    public void deleteTask(Long userId, Long taskId){
        Task task = taskRepository.findById(taskId)
                .filter(t-> t.getUser().getId().equals(userId))
                .orElseThrow(()-> new RuntimeException("Task not found"));
        taskRepository.delete(task);
    }

    public TaskResponse getById(Long userId, Long taskId){
        Task task = taskRepository.findById(taskId).orElseThrow(()-> new RuntimeException("Task not found"));
        if (!task.getUser().getId().equals(userId))  throw new RuntimeException("Forbidden");
        return new  TaskResponse (task.getId(),task.getTitle(), task.getDescription(),task.getStatus(),task.getDueDate(),
                task.getCreatedAt(),task.getUpdatedAt());
    }

















}
