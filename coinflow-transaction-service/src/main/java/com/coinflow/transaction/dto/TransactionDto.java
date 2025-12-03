package com.coinflow.transaction.dto;

import com.coinflow.transaction.entity.TransactionStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

public class TransactionDto {

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TransactionRequest {
        private Long senderUserId;
        private Long receiverUserId;
        private BigDecimal amount;
        private String idempotencyKey;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TransactionResponse {
        private Long id;
        private TransactionStatus status;
        private String failureReason;
    }
}
