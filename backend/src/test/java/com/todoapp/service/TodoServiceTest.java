package com.todoapp.service;

import com.todoapp.dto.TodoRequest;
import com.todoapp.dto.TodoUpdateRequest;
import com.todoapp.entity.Todo;
import com.todoapp.repository.TodoRepository;
import com.todoapp.service.impl.TodoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {
    
    @Mock
    private TodoRepository todoRepository;
    
    @InjectMocks
    private TodoServiceImpl todoService;
    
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
    void testGetAllTodos() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Todo> todoPage = new PageImpl<>(Arrays.asList(testTodo), pageable, 1);
        when(todoRepository.findByCompleted(any(), any(Pageable.class))).thenReturn(todoPage);
        
        // When
        Page<Todo> result = todoService.getAllTodos(null, pageable);
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(todoRepository).findByCompleted(null, pageable);
    }
    
    @Test
    void testGetTodoById() {
        // Given
        when(todoRepository.findById(1L)).thenReturn(Optional.of(testTodo));
        
        // When
        Todo result = todoService.getTodoById(1L);
        
        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(todoRepository).findById(1L);
    }
    
    @Test
    void testGetTodoByIdNotFound() {
        // Given
        when(todoRepository.findById(999L)).thenReturn(Optional.empty());
        
        // When & Then
        assertThrows(RuntimeException.class, () -> todoService.getTodoById(999L));
        verify(todoRepository).findById(999L);
    }
    
    @Test
    void testCreateTodo() {
        // Given
        when(todoRepository.save(any(Todo.class))).thenReturn(testTodo);
        
        // When
        Todo result = todoService.createTodo(todoRequest);
        
        // Then
        assertNotNull(result);
        verify(todoRepository).save(any(Todo.class));
    }
    
    @Test
    void testUpdateTodo() {
        // Given
        when(todoRepository.findById(1L)).thenReturn(Optional.of(testTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(testTodo);
        
        // When
        Todo result = todoService.updateTodo(1L, updateRequest);
        
        // Then
        assertNotNull(result);
        verify(todoRepository).findById(1L);
        verify(todoRepository).save(any(Todo.class));
    }
    
    @Test
    void testDeleteTodo() {
        // Given
        when(todoRepository.existsById(1L)).thenReturn(true);
        doNothing().when(todoRepository).deleteById(1L);
        
        // When
        todoService.deleteTodo(1L);
        
        // Then
        verify(todoRepository).existsById(1L);
        verify(todoRepository).deleteById(1L);
    }
    
    @Test
    void testDeleteTodoNotFound() {
        // Given
        when(todoRepository.existsById(999L)).thenReturn(false);
        
        // When & Then
        assertThrows(RuntimeException.class, () -> todoService.deleteTodo(999L));
        verify(todoRepository).existsById(999L);
        verify(todoRepository, never()).deleteById(any());
    }
    
    @Test
    void testToggleTodoStatus() {
        // Given
        when(todoRepository.findById(1L)).thenReturn(Optional.of(testTodo));
        when(todoRepository.save(any(Todo.class))).thenReturn(testTodo);
        
        // When
        Todo result = todoService.toggleTodoStatus(1L);
        
        // Then
        assertNotNull(result);
        verify(todoRepository).findById(1L);
        verify(todoRepository).save(any(Todo.class));
    }
    
    @Test
    void testDeleteCompletedTodos() {
        // Given
        List<Todo> completedTodos = Arrays.asList(testTodo);
        when(todoRepository.findAllCompleted()).thenReturn(completedTodos);
        doNothing().when(todoRepository).deleteAll(completedTodos);
        
        // When
        long result = todoService.deleteCompletedTodos();
        
        // Then
        assertEquals(1, result);
        verify(todoRepository).findAllCompleted();
        verify(todoRepository).deleteAll(completedTodos);
    }
    
    @Test
    void testDeleteAllTodos() {
        // Given
        when(todoRepository.countAll()).thenReturn(5L);
        doNothing().when(todoRepository).deleteAll();
        
        // When
        long result = todoService.deleteAllTodos();
        
        // Then
        assertEquals(5L, result);
        verify(todoRepository).countAll();
        verify(todoRepository).deleteAll();
    }
}
