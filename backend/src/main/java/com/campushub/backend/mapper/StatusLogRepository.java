package com.campushub.backend.mapper;

import com.campushub.backend.domain.TaskStatusLog;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface StatusLogRepository {

    int insert(TaskStatusLog log);

    List<TaskStatusLog> findByTaskId(@Param("taskId") Long taskId);

    List<TaskStatusLog> findByOrderId(@Param("orderId") Long orderId);
}
