
package org.example.repository;

import org.example.entity.Todo;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class TodoRepositoryTest {

    @Autowired
    private TodoRepository todoRepository;

    @Test
    void saveTodo_shouldPersistTodo() {

        Todo todo = new Todo("Learn JPA", false);

        Todo savedTodo = todoRepository.save(todo);

        assertNotNull(savedTodo.getId());
        assertEquals("Learn JPA", savedTodo.getTitle());
        assertFalse(savedTodo.isCompleted());
    }

    @Test
    void findById_shouldReturnTodo() {

        Todo todo = todoRepository.save(
                new Todo("Learn Hibernate", false)
        );

        Optional<Todo> result =
                todoRepository.findById(todo.getId());

        assertTrue(result.isPresent());
        assertEquals("Learn Hibernate",
                result.get().getTitle());
    }

    @Test
    void deleteTodo_shouldRemoveTodo() {

        Todo todo = todoRepository.save(
                new Todo("Delete this task", false)
        );

        Long id = todo.getId();

        todoRepository.deleteById(id);

        assertFalse(todoRepository.existsById(id));
    }
}
