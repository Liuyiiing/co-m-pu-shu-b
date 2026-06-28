package com.campushub.backend.mapper;

import com.campushub.backend.domain.Notification;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface NotificationRepository {

    int insert(Notification notification);

    List<Notification> findByReceiverId(@Param("userId") Long userId);

    Notification findById(@Param("notificationId") Long notificationId);

    int markAsRead(@Param("notificationId") Long notificationId, @Param("userId") Long userId);
}
