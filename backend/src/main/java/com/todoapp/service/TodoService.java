package com.todoapp.service;

import com.todoapp.dto.TodoRequest;
import com.todoapp.dto.TodoUpdateRequest;
import com.todoapp.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TodoService {
    
    Page<Todo> getAllTodos(Boolean completed, Pageable pageable);
    
    Todo getTodoById(Long id);
    
    Todo createTodo(TodoRequest todoRequest);
    
    Todo updateTodo(Long id, TodoUpdateRequest todoUpdateRequest);
    
    void deleteTodo(Long id);
    
    Todo toggleTodoStatus(Long id);
    
    long deleteCompletedTodos();
    
    long deleteAllTodos();
    
    List<Todo> getAllTodosList();
}
