package com.campushub.backend.domain;

import com.campushub.backend.common.enums.OrderStatus;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskOrder {

    private Long id;
    private Long taskId;
    private Long providerId;
    private OrderStatus orderStatus;
    private LocalDateTime acceptedAt;
    private LocalDateTime providerCompleteAt;
    private LocalDateTime requesterConfirmAt;
    private LocalDateTime cancelledAt;
    private Long cancelBy;
    private String cancelReason;
    private String disputeReason;
    private Integer version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public void accept() {
        this.orderStatus = OrderStatus.ACCEPTED;
        this.acceptedAt = LocalDateTime.now();
    }

    public void submitCompletion() {
        this.orderStatus = OrderStatus.PENDING_CONFIRM;
        this.providerCompleteAt = LocalDateTime.now();
    }

    public void confirmCompletion() {
        this.orderStatus = OrderStatus.COMPLETED;
        this.requesterConfirmAt = LocalDateTime.now();
    }

    public void cancel(Long operatorId, String reason) {
        this.orderStatus = OrderStatus.CANCELLED;
        this.cancelBy = operatorId;
        this.cancelReason = reason;
        this.cancelledAt = LocalDateTime.now();
    }

    public void raiseDispute(String reason) {
        this.orderStatus = OrderStatus.DISPUTED;
        this.disputeReason = reason;
    }
}
