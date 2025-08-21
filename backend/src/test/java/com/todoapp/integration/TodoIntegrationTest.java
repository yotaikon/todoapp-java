package com.todoapp.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.todoapp.dto.TodoRequest;
import com.todoapp.dto.TodoUpdateRequest;
import com.todoapp.entity.Todo;
import com.todoapp.repository.TodoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ActiveProfiles("test")
class TodoIntegrationTest {
    
    @Autowired
    private TodoRepository todoRepository;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    private String baseUrl;
    
    @LocalServerPort
    private int port;
    
    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api/v1/todos";
        todoRepository.deleteAll();
        System.out.println("测试服务器运行在端口: " + port);
        System.out.println("基础URL: " + baseUrl);
    }
    
    @Test
    void testCreateAndGetTodo() throws Exception {
        // Given
        TodoRequest todoRequest = new TodoRequest();
        todoRequest.setTitle("测试待办事项");
        todoRequest.setDescription("测试描述");
        todoRequest.setPriority(1);
        
        // When & Then - 创建待办事项
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<TodoRequest> request = new HttpEntity<>(todoRequest, headers);
        
        ResponseEntity<String> response = restTemplate.postForEntity(baseUrl, request, String.class);
        
        System.out.println("创建响应状态: " + response.getStatusCode());
        System.out.println("创建响应体: " + response.getBody());
        
        assertEquals(201, response.getStatusCodeValue());
        
        // 验证待办事项已保存到数据库
        assertEquals(1, todoRepository.count());
        Todo savedTodo = todoRepository.findAll().get(0);
        assertEquals("测试待办事项", savedTodo.getTitle());
        assertEquals("测试描述", savedTodo.getDescription());
        assertEquals(1, savedTodo.getPriority());
        assertFalse(savedTodo.getCompleted());
    }
    
    @Test
    void testUpdateTodo() throws Exception {
        // Given - 先创建一个待办事项
        Todo todo = new Todo();
        todo.setTitle("原始标题");
        todo.setDescription("原始描述");
        todo.setCompleted(false);
        todo.setPriority(0);
        Todo savedTodo = todoRepository.save(todo);
        
        System.out.println("保存的待办事项ID: " + savedTodo.getId());
        
        TodoUpdateRequest updateRequest = new TodoUpdateRequest();
        updateRequest.setTitle("更新后的标题");
        updateRequest.setCompleted(true);
        updateRequest.setPriority(2);
        
        // When & Then - 更新待办事项
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<TodoUpdateRequest> request = new HttpEntity<>(updateRequest, headers);
        
        String updateUrl = baseUrl + "/" + savedTodo.getId();
        System.out.println("更新URL: " + updateUrl);
        
        ResponseEntity<String> response = restTemplate.exchange(
            updateUrl, 
            HttpMethod.PUT, 
            request, 
            String.class
        );
        
        System.out.println("更新响应状态: " + response.getStatusCode());
        System.out.println("更新响应体: " + response.getBody());
        
        assertEquals(200, response.getStatusCodeValue());
        
        // 验证数据库中的更新
        Todo updatedTodo = todoRepository.findById(savedTodo.getId()).orElse(null);
        assertNotNull(updatedTodo);
        assertEquals("更新后的标题", updatedTodo.getTitle());
        assertTrue(updatedTodo.getCompleted());
        assertEquals(2, updatedTodo.getPriority());
    }
    
    @Test
    void testToggleTodoStatus() throws Exception {
        // Given - 创建一个未完成的待办事项
        Todo todo = new Todo();
        todo.setTitle("测试待办事项");
        todo.setCompleted(false);
        Todo savedTodo = todoRepository.save(todo);
        
        // When & Then - 切换状态
        ResponseEntity<String> response = restTemplate.exchange(
            baseUrl + "/" + savedTodo.getId() + "/toggle",
            HttpMethod.PATCH,
            null,
            String.class
        );
        
        assertEquals(200, response.getStatusCodeValue());
        
        // 验证数据库中的状态变化
        Todo toggledTodo = todoRepository.findById(savedTodo.getId()).orElse(null);
        assertNotNull(toggledTodo);
        assertTrue(toggledTodo.getCompleted());
    }
    
    @Test
    void testDeleteTodo() throws Exception {
        // Given - 创建一个待办事项
        Todo todo = new Todo();
        todo.setTitle("待删除的待办事项");
        Todo savedTodo = todoRepository.save(todo);
        
        // When & Then - 删除待办事项
        ResponseEntity<String> response = restTemplate.exchange(
            baseUrl + "/" + savedTodo.getId(),
            HttpMethod.DELETE,
            null,
            String.class
        );
        
        assertEquals(200, response.getStatusCodeValue());
        
        // 验证已从数据库中删除
        assertEquals(0, todoRepository.count());
        assertFalse(todoRepository.existsById(savedTodo.getId()));
    }
    
    @Test
    void testDeleteCompletedTodos() throws Exception {
        // Given - 创建多个待办事项，部分已完成
        Todo todo1 = new Todo();
        todo1.setTitle("未完成的待办事项1");
        todo1.setCompleted(false);
        todoRepository.save(todo1);
        
        Todo todo2 = new Todo();
        todo2.setTitle("已完成的待办事项1");
        todo2.setCompleted(true);
        todoRepository.save(todo2);
        
        Todo todo3 = new Todo();
        todo3.setTitle("已完成的待办事项2");
        todo3.setCompleted(true);
        todoRepository.save(todo3);
        
        assertEquals(3, todoRepository.count());
        
        // When & Then - 删除已完成的待办事项
        ResponseEntity<String> response = restTemplate.exchange(
            baseUrl + "/completed",
            HttpMethod.DELETE,
            null,
            String.class
        );
        
        assertEquals(200, response.getStatusCodeValue());
        
        // 验证只有未完成的待办事项保留
        assertEquals(1, todoRepository.count());
        assertTrue(todoRepository.findAll().stream().noneMatch(Todo::getCompleted));
    }
    
    @Test
    void testGetAllTodosWithPagination() throws Exception {
        // Given - 创建多个待办事项
        for (int i = 1; i <= 15; i++) {
            Todo todo = new Todo();
            todo.setTitle("待办事项" + i);
            todo.setCompleted(i % 2 == 0); // 偶数编号的为已完成
            todoRepository.save(todo);
        }
        
        assertEquals(15, todoRepository.count());
        
        // When & Then - 测试分页查询
        ResponseEntity<String> response = restTemplate.getForEntity(
            baseUrl + "?limit=5&offset=0",
            String.class
        );
        
        assertEquals(200, response.getStatusCodeValue());
        
        // 测试过滤已完成的项目
        ResponseEntity<String> response2 = restTemplate.getForEntity(
            baseUrl + "?completed=true&limit=10&offset=0",
            String.class
        );
        
        assertEquals(200, response2.getStatusCodeValue());
    }

    @Test
    void testHealthCheck() throws Exception {
        // 测试健康检查端点
        ResponseEntity<String> response = restTemplate.getForEntity(
            "http://localhost:" + port + "/health",
            String.class
        );
        
        System.out.println("健康检查响应状态: " + response.getStatusCode());
        System.out.println("健康检查响应体: " + response.getBody());
        
        assertEquals(200, response.getStatusCodeValue());
    }
}
