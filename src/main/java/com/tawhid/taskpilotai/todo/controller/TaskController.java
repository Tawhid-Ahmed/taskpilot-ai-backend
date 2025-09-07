package com.tawhid.taskpilotai.todo.controller;

import com.tawhid.taskpilotai.auth.repository.UserRepository;
import com.tawhid.taskpilotai.todo.dto.TaskRequest;
import com.tawhid.taskpilotai.todo.dto.TaskResponse;
import com.tawhid.taskpilotai.todo.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskService taskService;
    private final UserRepository userRepository;

    private Long currentUserId(Authentication authentication) {
        var username = authentication.getName();
        return userRepository.findByUsername(username)
                .map(u-> u.getId())
                .orElseThrow(()-> new UsernameNotFoundException("Username not found"));
    }

   @PostMapping
   public ResponseEntity<TaskResponse> create(Authentication authentication, @RequestBody TaskRequest taskRequest) {
        Long userId = currentUserId(authentication);
        var created = taskService.createTask(userId, taskRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
                //(ResponseEntity<TaskResponse>) ResponseEntity.status(HttpStatus.CREATED);
   }
   @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks(Authentication authentication) {
        Long userId = currentUserId(authentication);
        return ResponseEntity.ok(taskService.getTasks(userId));
   }
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTask(@PathVariable Long id, Authentication authentication) {
        Long userId = currentUserId(authentication);
        return ResponseEntity.ok(taskService.getById(userId, id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(Authentication authentication,@PathVariable Long id, @RequestBody TaskRequest taskRequest) {
        Long userId = currentUserId(authentication);
        return ResponseEntity.ok(taskService.updateTask(userId, id, taskRequest));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?>  deleteTask(@PathVariable Long id, Authentication authentication) {
        Long userId = currentUserId(authentication);
        taskService.deleteTask(userId, id);
        return ResponseEntity.noContent().build();
    }
}
