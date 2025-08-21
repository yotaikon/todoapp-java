package com.todoapp.repository;

import com.todoapp.entity.Todo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TodoRepository extends JpaRepository<Todo, Long> {
    
    @Query("SELECT t FROM Todo t WHERE (:completed IS NULL OR t.completed = :completed)")
    Page<Todo> findByCompleted(@Param("completed") Boolean completed, Pageable pageable);
    
    @Query("SELECT t FROM Todo t WHERE t.completed = true")
    List<Todo> findAllCompleted();
    
    @Query("SELECT COUNT(t) FROM Todo t WHERE t.completed = true")
    long countCompleted();
    
    @Query("SELECT COUNT(t) FROM Todo t")
    long countAll();
}
