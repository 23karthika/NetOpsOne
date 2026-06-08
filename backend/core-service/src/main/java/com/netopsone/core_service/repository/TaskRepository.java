package com.netopsone.core_service.repository;

import com.netopsone.core_service.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByUserId(Integer userId);
    List<Task> findByUserIdAndStatus(Integer userId, Task.Status status);
}
