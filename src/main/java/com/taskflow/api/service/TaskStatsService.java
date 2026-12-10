package com.taskflow.api.service;

import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.dto.TaskStatsResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskStatsService {

    private final TaskService taskService;
    private final String environment;

    public TaskStatsService(
            TaskService taskService,
            @Value("${taskflow.environment:Desconocido}") String environment
    ) {
        this.taskService = taskService;
        this.environment = environment;
    }

    @Transactional(readOnly = true)
    public TaskStatsResponse calculateStats() {
        List<TaskResponseDTO> tasks = this.taskService.getAllTasks(null, null);
        int total = tasks.size();
        int completed = (int) tasks.stream().filter(TaskResponseDTO::completed).count();
        int pending = total - completed;

        return new TaskStatsResponse(total, completed, pending, this.environment);
    }
}
