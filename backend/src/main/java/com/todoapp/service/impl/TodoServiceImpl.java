package com.todoapp.service.impl;

import com.todoapp.dto.TodoRequest;
import com.todoapp.dto.TodoUpdateRequest;
import com.todoapp.entity.Todo;
import com.todoapp.repository.TodoRepository;
import com.todoapp.service.TodoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TodoServiceImpl implements TodoService {
    
    private final TodoRepository todoRepository;
    
    @Override
    @Transactional(readOnly = true)
    public Page<Todo> getAllTodos(Boolean completed, Pageable pageable) {
        return todoRepository.findByCompleted(completed, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Todo getTodoById(Long id) {
        return todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found with id: " + id));
    }
    
    @Override
    public Todo createTodo(TodoRequest todoRequest) {
        Todo todo = new Todo();
        todo.setTitle(todoRequest.getTitle());
        todo.setDescription(todoRequest.getDescription());
        todo.setPriority(todoRequest.getPriority());
        todo.setDueDate(todoRequest.getDueDate());
        todo.setCompleted(false);
        
        return todoRepository.save(todo);
    }
    
    @Override
    public Todo updateTodo(Long id, TodoUpdateRequest todoUpdateRequest) {
        Todo todo = getTodoById(id);
        
        if (todoUpdateRequest.getTitle() != null) {
            todo.setTitle(todoUpdateRequest.getTitle());
        }
        if (todoUpdateRequest.getDescription() != null) {
            todo.setDescription(todoUpdateRequest.getDescription());
        }
        if (todoUpdateRequest.getCompleted() != null) {
            todo.setCompleted(todoUpdateRequest.getCompleted());
        }
        if (todoUpdateRequest.getPriority() != null) {
            todo.setPriority(todoUpdateRequest.getPriority());
        }
        if (todoUpdateRequest.getDueDate() != null) {
            todo.setDueDate(todoUpdateRequest.getDueDate());
        }
        
        return todoRepository.save(todo);
    }
    
    @Override
    public void deleteTodo(Long id) {
        if (!todoRepository.existsById(id)) {
            throw new RuntimeException("Todo not found with id: " + id);
        }
        todoRepository.deleteById(id);
    }
    
    @Override
    public Todo toggleTodoStatus(Long id) {
        Todo todo = getTodoById(id);
        todo.setCompleted(!todo.getCompleted());
        return todoRepository.save(todo);
    }
    
    @Override
    public long deleteCompletedTodos() {
        List<Todo> completedTodos = todoRepository.findAllCompleted();
        long count = completedTodos.size();
        todoRepository.deleteAll(completedTodos);
        return count;
    }
    
    @Override
    public long deleteAllTodos() {
        long count = todoRepository.countAll();
        todoRepository.deleteAll();
        return count;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Todo> getAllTodosList() {
        return todoRepository.findAll();
    }
}
