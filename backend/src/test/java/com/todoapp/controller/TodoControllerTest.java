package com.todoapp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todoapp.dto.TodoRequest;
import com.todoapp.dto.TodoUpdateRequest;
import com.todoapp.entity.Todo;
import com.todoapp.service.TodoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TodoController.class)
class TodoControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private TodoService todoService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private Todo testTodo;
    private TodoRequest todoRequest;
    private TodoUpdateRequest updateRequest;
    
    @BeforeEach
    void setUp() {
        testTodo = new Todo();
        testTodo.setId(1L);
        testTodo.setTitle("测试待办事项");
        testTodo.setDescription("测试描述");
        testTodo.setCompleted(false);
        testTodo.setPriority(1);
        testTodo.setCreatedAt(LocalDateTime.now());
        testTodo.setUpdatedAt(LocalDateTime.now());
        
        todoRequest = new TodoRequest();
        todoRequest.setTitle("新待办事项");
        todoRequest.setDescription("新描述");
        todoRequest.setPriority(2);
        
        updateRequest = new TodoUpdateRequest();
        updateRequest.setTitle("更新的标题");
        updateRequest.setCompleted(true);
    }
    
    @Test
    void testGetAllTodos() throws Exception {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Todo> todoPage = new PageImpl<>(Arrays.asList(testTodo), pageable, 1);
        when(todoService.getAllTodos(any(), any(Pageable.class))).thenReturn(todoPage);
        
        // When & Then
        mockMvc.perform(get("/api/v1/todos")
                        .param("limit", "10")
                        .param("offset", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("success"))
                .andExpect(jsonPath("$.data.total").value(1));
        
        verify(todoService).getAllTodos(null, any(Pageable.class));
    }
    
    @Test
    void testGetTodoById() throws Exception {
        // Given
        when(todoService.getTodoById(1L)).thenReturn(testTodo);
        
        // When & Then
        mockMvc.perform(get("/api/v1/todos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value(1));
        
        verify(todoService).getTodoById(1L);
    }
    
    @Test
    void testCreateTodo() throws Exception {
        // Given
        when(todoService.createTodo(any(TodoRequest.class))).thenReturn(testTodo);
        
        // When & Then
        mockMvc.perform(post("/api/v1/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(todoRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(201))
                .andExpect(jsonPath("$.message").value("Todo created successfully"));
        
        verify(todoService).createTodo(any(TodoRequest.class));
    }
    
    @Test
    void testUpdateTodo() throws Exception {
        // Given
        when(todoService.updateTodo(eq(1L), any(TodoUpdateRequest.class))).thenReturn(testTodo);
        
        // When & Then
        mockMvc.perform(put("/api/v1/todos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("Todo updated successfully"));
        
        verify(todoService).updateTodo(eq(1L), any(TodoUpdateRequest.class));
    }
    
    @Test
    void testDeleteTodo() throws Exception {
        // Given
        doNothing().when(todoService).deleteTodo(1L);
        
        // When & Then
        mockMvc.perform(delete("/api/v1/todos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("Todo deleted successfully"));
        
        verify(todoService).deleteTodo(1L);
    }
    
    @Test
    void testToggleTodoStatus() throws Exception {
        // Given
        when(todoService.toggleTodoStatus(1L)).thenReturn(testTodo);
        
        // When & Then
        mockMvc.perform(patch("/api/v1/todos/1/toggle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("Todo status toggled successfully"));
        
        verify(todoService).toggleTodoStatus(1L);
    }
    
    @Test
    void testDeleteCompletedTodos() throws Exception {
        // Given
        when(todoService.deleteCompletedTodos()).thenReturn(3L);
        
        // When & Then
        mockMvc.perform(delete("/api/v1/todos/completed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("Completed todos deleted successfully"))
                .andExpect(jsonPath("$.data.deleted_count").value(3));
        
        verify(todoService).deleteCompletedTodos();
    }
    
    @Test
    void testDeleteAllTodos() throws Exception {
        // Given
        when(todoService.deleteAllTodos()).thenReturn(5L);
        
        // When & Then
        mockMvc.perform(delete("/api/v1/todos/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("All todos deleted successfully"))
                .andExpect(jsonPath("$.data.deleted_count").value(5));
        
        verify(todoService).deleteAllTodos();
    }
    
    @Test
    void testCreateTodoValidation() throws Exception {
        // Given
        TodoRequest invalidRequest = new TodoRequest();
        // 不设置title，应该验证失败
        
        // When & Then
        mockMvc.perform(post("/api/v1/todos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
        
        verify(todoService, never()).createTodo(any());
    }
}
