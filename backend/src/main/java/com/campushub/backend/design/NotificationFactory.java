package com.campushub.backend.design;

import com.campushub.backend.common.enums.NotificationType;
import com.campushub.backend.domain.Notification;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

@Component
public class NotificationFactory {

    public Notification build(NotificationEvent event) {
        return switch (event.getType()) {
            case TASK_ACCEPTED -> buildTaskAccepted(event);
            case COMPLETION_SUBMITTED -> buildCompletionSubmitted(event);
            case REVIEW_CREATED -> buildReviewCreated(event);
            case REPORT_HANDLED -> buildReportHandled(event);
            case TASK_AUDITED -> buildTaskAudited(event);
            case DISPUTE_RESOLVED -> buildDisputeResolved(event);
        };
    }

    public Notification buildTaskAccepted(NotificationEvent event) {
        return buildNotification(
                event,
                NotificationType.TASK_ACCEPTED,
                defaultText(event.getTitle(), "任务已被接单"),
                defaultText(event.getContent(), "你的任务已有服务方接单")
        );
    }

    public Notification buildCompletionSubmitted(NotificationEvent event) {
        return buildNotification(
                event,
                NotificationType.COMPLETION_SUBMITTED,
                defaultText(event.getTitle(), "任务完成待确认"),
                defaultText(event.getContent(), "服务方已提交完成凭证，请及时确认")
        );
    }

    public Notification buildReviewCreated(NotificationEvent event) {
        return buildNotification(
                event,
                NotificationType.REVIEW_CREATED,
                defaultText(event.getTitle(), "你收到一条新评价"),
                defaultText(event.getContent(), "任务评价已生成，可前往个人主页查看")
        );
    }

    public Notification buildReportHandled(NotificationEvent event) {
        return buildNotification(
                event,
                NotificationType.REPORT_HANDLED,
                defaultText(event.getTitle(), "举报已处理"),
                defaultText(event.getContent(), "你的举报已有处理结果")
        );
    }

    public Notification buildTaskAudited(NotificationEvent event) {
        return buildNotification(
                event,
                NotificationType.TASK_AUDITED,
                defaultText(event.getTitle(), "任务审核结果已更新"),
                defaultText(event.getContent(), "管理员已处理你的任务发布申请")
        );
    }

    public Notification buildDisputeResolved(NotificationEvent event) {
        return buildNotification(
                event,
                NotificationType.DISPUTE_RESOLVED,
                defaultText(event.getTitle(), "争议订单已处理"),
                defaultText(event.getContent(), "管理员已给出争议处理结果")
        );
    }

    private Notification buildNotification(NotificationEvent event, NotificationType type, String title, String content) {
        return Notification.builder()
                .receiverId(event.getReceiverId())
                .senderId(event.getSenderId())
                .notificationType(type)
                .title(title)
                .content(content)
                .relatedType(event.getRelatedType())
                .relatedId(event.getRelatedId())
                .isRead(Boolean.FALSE)
                .createdAt(LocalDateTime.now())
                .build();
    }

    private String defaultText(String value, String defaultText) {
        return value == null || value.isBlank() ? defaultText : value;
    }
}
