package com.tawhid.taskpilotai.todo.dto;

import com.tawhid.taskpilotai.todo.entity.TaskStatus;

import java.time.Instant;
import java.time.LocalDate;

public record TaskResponse(Long id, String title, String description, TaskStatus status, LocalDate dueDate, Instant createdAt, Instant updatedAt) {
}
