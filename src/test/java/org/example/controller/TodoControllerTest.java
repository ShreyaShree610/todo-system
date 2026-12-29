
package org.example.controller;

import org.example.dto.TodoResponse;
import org.example.exception.TodoNotFoundException;
import org.example.service.TodoService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TodoController.class)
@AutoConfigureMockMvc(addFilters = false)
class TodoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TodoService todoService;

    @Test
    void createTodo_shouldReturn201() throws Exception {

        when(todoService.createTodo(any()))
                .thenReturn(new TodoResponse(
                        1L, "Learn Java", false
                ));

        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Learn Java",
                                  "completed": false
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Learn Java"));
    }

    @Test
    void createTodo_shouldReturn400ForInvalidTitle()
            throws Exception {

        mockMvc.perform(post("/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "completed": false
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title")
                        .value("Validation Error"));

        verifyNoInteractions(todoService);
    }

    @Test
    void getAllTodos_shouldReturnList() throws Exception {

        when(todoService.getAllTodos())
                .thenReturn(List.of(
                        new TodoResponse(1L, "Learn Java", false)
                ));

        mockMvc.perform(get("/todos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title")
                        .value("Learn Java"));
    }

    @Test
    void getTodoById_shouldReturn404WhenNotFound()
            throws Exception {

        when(todoService.getTodoById(99L))
                .thenThrow(new TodoNotFoundException(99L));

        mockMvc.perform(get("/todos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title")
                        .value("Todo Not Found"));
    }

    @Test
    void updateTodo_shouldReturn200() throws Exception {

        when(todoService.updateTodo(eq(1L), any()))
                .thenReturn(new TodoResponse(
                        1L, "Updated Java", true
                ));

        mockMvc.perform(put("/todos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Updated Java",
                                  "completed": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    void deleteTodo_shouldReturn204() throws Exception {

        doNothing().when(todoService).deleteTodo(1L);

        mockMvc.perform(delete("/todos/1"))
                .andExpect(status().isNoContent());

        verify(todoService).deleteTodo(1L);
    }
}
