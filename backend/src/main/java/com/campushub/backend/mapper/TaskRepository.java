package com.campushub.backend.mapper;

import com.campushub.backend.dto.AdminTaskQuery;
import com.campushub.backend.domain.Task;
import com.campushub.backend.dto.TaskQueryRequest;
import com.campushub.backend.vo.AdminTaskSummaryResponse;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface TaskRepository {

    int insert(Task task);

    Task findById(@Param("id") Long id);

    Task lockAndFindById(@Param("id") Long id);

    List<Task> findPage(TaskQueryRequest query);

    long countPage(TaskQueryRequest query);

    List<AdminTaskSummaryResponse> findAdminTaskPage(@Param("query") AdminTaskQuery query);

    long countAdminTaskPage(@Param("query") AdminTaskQuery query);

    int update(Task task);
}
