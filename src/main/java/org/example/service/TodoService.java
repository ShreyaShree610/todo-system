
package org.example.service;

import org.example.dto.TodoRequest;
import org.example.dto.TodoResponse;
import org.example.entity.Todo;
import org.example.exception.TodoNotFoundException;
import org.example.repository.TodoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TodoService {

    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    public TodoResponse createTodo(TodoRequest request) {

        Todo todo = new Todo(
                request.title(),
                request.completed()
        );

        return toResponse(todoRepository.save(todo));
    }

    @Transactional(readOnly = true)
    public List<TodoResponse> getAllTodos() {

        return todoRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TodoResponse getTodoById(Long id) {

        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));

        return toResponse(todo);
    }

    public TodoResponse updateTodo(Long id, TodoRequest request) {

        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));

        todo.setTitle(request.title());
        todo.setCompleted(request.completed());

        return toResponse(todoRepository.save(todo));
    }

    public void deleteTodo(Long id) {

        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));

        todoRepository.delete(todo);
    }

    private TodoResponse toResponse(Todo todo) {

        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.isCompleted()
        );
    }
}
