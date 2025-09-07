package com.tawhid.taskpilotai.todo.dto;

import com.tawhid.taskpilotai.todo.entity.TaskStatus;

import java.time.LocalDate;

public record TaskRequest(String title, String description, TaskStatus status, LocalDate dueDate) {
}
