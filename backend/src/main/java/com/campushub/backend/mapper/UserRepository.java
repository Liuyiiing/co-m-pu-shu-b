package com.campushub.backend.mapper;

import com.campushub.backend.domain.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface UserRepository {

    User findById(@Param("id") Long id);

    User findByStudentNo(@Param("studentNo") String studentNo);

    int insert(User user);

    int update(User user);
}
