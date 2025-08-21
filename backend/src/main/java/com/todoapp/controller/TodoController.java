package com.todoapp.controller;

import com.todoapp.dto.ApiResponse;
import com.todoapp.dto.TodoRequest;
import com.todoapp.dto.TodoUpdateRequest;
import com.todoapp.entity.Todo;
import com.todoapp.service.TodoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/todos")
@RequiredArgsConstructor
@Tag(name = "Todo管理", description = "待办事项管理API")
public class TodoController {
    
    private final TodoService todoService;
    
    @GetMapping
    @Operation(summary = "获取所有待办事项", description = "支持分页和状态过滤")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAllTodos(
            @RequestParam(required = false) Boolean completed,
            @RequestParam(defaultValue = "100") int limit,
            @RequestParam(defaultValue = "0") int offset) {
        
        Pageable pageable = PageRequest.of(offset / limit, limit);
        Page<Todo> todos = todoService.getAllTodos(completed, pageable);
        
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("content", todos.getContent());
        responseData.put("total", todos.getTotalElements());
        responseData.put("page", todos.getNumber());
        responseData.put("size", todos.getSize());
        
        return ResponseEntity.ok(ApiResponse.success(responseData));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "根据ID获取待办事项")
    public ResponseEntity<ApiResponse<Todo>> getTodoById(@PathVariable Long id) {
        Todo todo = todoService.getTodoById(id);
        return ResponseEntity.ok(ApiResponse.success(todo));
    }
    
    @PostMapping
    @Operation(summary = "创建新的待办事项")
    public ResponseEntity<ApiResponse<Todo>> createTodo(@Valid @RequestBody TodoRequest todoRequest) {
        Todo createdTodo = todoService.createTodo(todoRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Todo created successfully", createdTodo));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "更新待办事项")
    public ResponseEntity<ApiResponse<Todo>> updateTodo(
            @PathVariable Long id,
            @RequestBody TodoUpdateRequest todoUpdateRequest) {
        Todo updatedTodo = todoService.updateTodo(id, todoUpdateRequest);
        return ResponseEntity.ok(ApiResponse.success("Todo updated successfully", updatedTodo));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除待办事项")
    public ResponseEntity<ApiResponse<String>> deleteTodo(@PathVariable Long id) {
        todoService.deleteTodo(id);
        return ResponseEntity.ok(ApiResponse.success("Todo deleted successfully", "success"));
    }
    
    @PatchMapping("/{id}/toggle")
    @Operation(summary = "切换待办事项完成状态")
    public ResponseEntity<ApiResponse<Todo>> toggleTodoStatus(@PathVariable Long id) {
        Todo todo = todoService.toggleTodoStatus(id);
        return ResponseEntity.ok(ApiResponse.success("Todo status toggled successfully", todo));
    }
    
    @DeleteMapping("/completed")
    @Operation(summary = "批量删除已完成的待办事项")
    public ResponseEntity<ApiResponse<Map<String, Object>>> deleteCompletedTodos() {
        long deletedCount = todoService.deleteCompletedTodos();
        Map<String, Object> response = new HashMap<>();
        response.put("deleted_count", deletedCount);
        return ResponseEntity.ok(ApiResponse.success("Completed todos deleted successfully", response));
    }
    
    @DeleteMapping("/all")
    @Operation(summary = "清空所有待办事项")
    public ResponseEntity<ApiResponse<Map<String, Object>>> deleteAllTodos() {
        long deletedCount = todoService.deleteAllTodos();
        Map<String, Object> response = new HashMap<>();
        response.put("deleted_count", deletedCount);
        return ResponseEntity.ok(ApiResponse.success("All todos deleted successfully", response));
    }
}
