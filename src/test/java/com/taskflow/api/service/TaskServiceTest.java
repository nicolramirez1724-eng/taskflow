package com.taskflow.api.service;

import com.taskflow.api.dto.TaskRequestDTO;
import com.taskflow.api.dto.TaskResponseDTO;
import com.taskflow.api.model.Task;
import com.taskflow.api.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void createTaskTrimsInputAndReturnsDto() {
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        TaskResponseDTO result = taskService.createTask(new TaskRequestDTO("  Nueva tarea  ", "  Descripción  "));

        assertThat(result.id()).isEqualTo(1L);
        assertThat(result.title()).isEqualTo("Nueva tarea");
        assertThat(result.description()).isEqualTo("Descripción");
        assertThat(result.completed()).isFalse();
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void createTaskRejectsBlankTitle() {
        assertThatThrownBy(() -> taskService.createTask(new TaskRequestDTO("   ", "Descripción")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("El título de la tarea no puede estar vacío");
        verifyNoInteractions(taskRepository);
    }

    @Test
    void createTaskAllowsNullDescription() {
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> {
            Task saved = invocation.getArgument(0);
            saved.setId(2L);
            return saved;
        });

        TaskResponseDTO result = taskService.createTask(new TaskRequestDTO("Título válido", null));

        assertThat(result.id()).isEqualTo(2L);
        assertThat(result.title()).isEqualTo("Título válido");
        assertThat(result.description()).isNull();
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void updateTaskUpdatesFieldsWhenFound() {
        Task existing = new Task("Título anterior", "Descripción anterior");
        existing.setId(1L);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<TaskResponseDTO> result = taskService.updateTask(
                1L,
                new TaskRequestDTO("  Título actualizado  ", "  Nueva descripción  ")
        );

        assertThat(result).isPresent();
        assertThat(result.get().title()).isEqualTo("Título actualizado");
        assertThat(result.get().description()).isEqualTo("Nueva descripción");
        verify(taskRepository).save(existing);
    }

    @Test
    void updateTaskAllowsNullDescription() {
        Task existing = new Task("Título anterior", "Descripción anterior");
        existing.setId(1L);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<TaskResponseDTO> result = taskService.updateTask(1L, new TaskRequestDTO("Título válido", null));

        assertThat(result).isPresent();
        assertThat(result.get().title()).isEqualTo("Título válido");
        assertThat(result.get().description()).isNull();
        verify(taskRepository).save(existing);
    }

    @Test
    void markAsCompletedUpdatesWhenFound() {
        Task existing = new Task("Estudiar JPA", "Repasar repositorios");
        existing.setId(1L);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(taskRepository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<TaskResponseDTO> result = taskService.markAsCompleted(1L);

        assertThat(result).isPresent();
        assertThat(result.get().completed()).isTrue();
        verify(taskRepository).save(existing);
    }

    @Test
    void markAsCompletedReturnsEmptyWhenNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<TaskResponseDTO> result = taskService.markAsCompleted(99L);

        assertThat(result).isEmpty();
        verify(taskRepository, never()).save(any());
    }

    @Test
    void deleteTaskReturnsTrueWhenExistsAndFalseOtherwise() {
        when(taskRepository.existsById(1L)).thenReturn(true);
        when(taskRepository.existsById(99L)).thenReturn(false);

        assertThat(taskService.deleteTask(1L)).isTrue();
        assertThat(taskService.deleteTask(99L)).isFalse();

        verify(taskRepository).deleteById(1L);
        verify(taskRepository, never()).deleteById(99L);
    }

    @Test
    void getAllTasksUsesAppropriateDerivedQuery() {
        Task sample = new Task("Spring Boot", "MySQL");
        sample.setId(1L);
        when(taskRepository.findByCompleted(true)).thenReturn(List.of(sample));
        when(taskRepository.findByTitleContainingIgnoreCase("Spring")).thenReturn(List.of(sample));
        when(taskRepository.findByCompletedAndTitleContainingIgnoreCase(false, "Spring")).thenReturn(List.of(sample));
        when(taskRepository.findAll()).thenReturn(List.of(sample));

        assertThat(taskService.getAllTasks(true, null)).hasSize(1);
        assertThat(taskService.getAllTasks(null, "  Spring  ")).hasSize(1);
        assertThat(taskService.getAllTasks(false, "Spring")).hasSize(1);
        assertThat(taskService.getAllTasks(null, "   ")).hasSize(1);

        verify(taskRepository).findByCompleted(true);
        verify(taskRepository).findByTitleContainingIgnoreCase("Spring");
        verify(taskRepository).findByCompletedAndTitleContainingIgnoreCase(false, "Spring");
        verify(taskRepository).findAll();
    }
}
