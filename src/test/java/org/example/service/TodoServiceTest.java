
package org.example.service;

import org.example.dto.TodoRequest;
import org.example.dto.TodoResponse;
import org.example.entity.Todo;
import org.example.exception.TodoNotFoundException;
import org.example.repository.TodoRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    @Mock
    private TodoRepository todoRepository;

    @InjectMocks
    private TodoService todoService;

    private Todo todo;

    @BeforeEach
    void setUp() {
        todo = new Todo("Learn Java", false);
    }

    @Test
    void createTodo_shouldReturnSavedTodo() {

        when(todoRepository.save(any(Todo.class)))
                .thenReturn(todo);

        TodoRequest request =
                new TodoRequest("Learn Java", false);

        TodoResponse response =
                todoService.createTodo(request);

        assertNotNull(response);
        assertEquals("Learn Java", response.title());
        assertFalse(response.completed());

        verify(todoRepository, times(1))
                .save(any(Todo.class));
    }

    @Test
    void getAllTodos_shouldReturnTodoList() {

        when(todoRepository.findAll())
                .thenReturn(List.of(todo));

        List<TodoResponse> response =
                todoService.getAllTodos();

        assertEquals(1, response.size());
        assertEquals("Learn Java", response.get(0).title());

        verify(todoRepository).findAll();
    }

    @Test
    void getTodoById_shouldReturnTodo() {

        when(todoRepository.findById(1L))
                .thenReturn(Optional.of(todo));

        TodoResponse response =
                todoService.getTodoById(1L);

        assertNotNull(response);
        assertEquals("Learn Java", response.title());

        verify(todoRepository).findById(1L);
    }

    @Test
    void getTodoById_shouldThrowExceptionWhenNotFound() {

        when(todoRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                TodoNotFoundException.class,
                () -> todoService.getTodoById(99L)
        );

        verify(todoRepository).findById(99L);
    }

    @Test
    void updateTodo_shouldUpdateExistingTodo() {

        when(todoRepository.findById(1L))
                .thenReturn(Optional.of(todo));

        when(todoRepository.save(todo))
                .thenReturn(todo);

        TodoRequest request =
                new TodoRequest("Learn Spring Boot", true);

        TodoResponse response =
                todoService.updateTodo(1L, request);

        assertEquals("Learn Spring Boot", response.title());
        assertTrue(response.completed());

        verify(todoRepository).save(todo);
    }

    @Test
    void updateTodo_shouldThrowExceptionWhenNotFound() {

        when(todoRepository.findById(99L))
                .thenReturn(Optional.empty());

        TodoRequest request =
                new TodoRequest("Learn Spring Boot", true);

        assertThrows(
                TodoNotFoundException.class,
                () -> todoService.updateTodo(99L, request)
        );

        verify(todoRepository, never()).save(any());
    }

    @Test
    void deleteTodo_shouldDeleteExistingTodo() {

        when(todoRepository.findById(1L))
                .thenReturn(Optional.of(todo));

        assertDoesNotThrow(
                () -> todoService.deleteTodo(1L)
        );

        verify(todoRepository).delete(todo);
    }

    @Test
    void deleteTodo_shouldThrowExceptionWhenNotFound() {

        when(todoRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                TodoNotFoundException.class,
                () -> todoService.deleteTodo(99L)
        );

        verify(todoRepository, never()).delete(any());
    }
}
