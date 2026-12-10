package com.taskflow.api.service;

import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.model.Task;
import com.taskflow.api.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getAllTasks(Boolean completed, String title) {
        boolean hasTitle = title != null && !title.isBlank();
        List<Task> tasks;
        if (completed != null && hasTitle) {
            tasks = taskRepository.findByCompletedAndTitleContainingIgnoreCase(completed, title.trim());
        } else if (completed != null) {
            tasks = taskRepository.findByCompleted(completed);
        } else if (hasTitle) {
            tasks = taskRepository.findByTitleContainingIgnoreCase(title.trim());
        } else {
            tasks = taskRepository.findAll();
        }
        return tasks.stream()
                .map(TaskResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<TaskResponseDTO> getTaskById(Long id) {
        return taskRepository.findById(id)
                .map(TaskResponseDTO::fromEntity);
    }

    @Transactional
    public TaskResponseDTO createTask(TaskRequestDTO requestDTO) {
        String normalizedTitle = validateAndNormalizeTitle(requestDTO != null ? requestDTO.title() : null);
        String normalizedDescription = normalizeDescription(requestDTO != null ? requestDTO.description() : null);
        Task task = new Task(normalizedTitle, normalizedDescription);
        Task savedTask = taskRepository.save(task);
        return TaskResponseDTO.fromEntity(savedTask);
    }

    @Transactional
    public Optional<TaskResponseDTO> updateTask(Long id, TaskRequestDTO requestDTO) {
        String normalizedTitle = validateAndNormalizeTitle(requestDTO != null ? requestDTO.title() : null);
        String normalizedDescription = normalizeDescription(requestDTO != null ? requestDTO.description() : null);
        return taskRepository.findById(id).map(existingTask -> {
            existingTask.setTitle(normalizedTitle);
            existingTask.setDescription(normalizedDescription);
            Task updatedTask = taskRepository.save(existingTask);
            return TaskResponseDTO.fromEntity(updatedTask);
        });
    }

    @Transactional
    public Optional<TaskResponseDTO> markAsCompleted(Long id) {
        return taskRepository.findById(id).map(task -> {
            task.setCompleted(true);
            Task updated = taskRepository.save(task);
            return TaskResponseDTO.fromEntity(updated);
        });
    }

    @Transactional
    public boolean deleteTask(Long id) {
        if (taskRepository.existsById(id)) {
            taskRepository.deleteById(id);
            return true;
        }
        return false;
    }

    private String validateAndNormalizeTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("El título de la tarea no puede estar vacío");
        }
        return title.trim();
    }

    private String normalizeDescription(String description) {
        return description != null ? description.trim() : null;
    }
}
