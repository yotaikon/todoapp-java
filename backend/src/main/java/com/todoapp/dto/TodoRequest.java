package com.todoapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TodoRequest {
    
    @NotBlank(message = "标题不能为空")
    private String title;
    
    private String description;
    
    @NotNull(message = "优先级不能为空")
    private Integer priority = 0;
    
    private LocalDateTime dueDate;
}
