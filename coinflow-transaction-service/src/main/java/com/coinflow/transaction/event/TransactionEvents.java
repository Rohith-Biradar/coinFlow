package com.coinflow.transaction.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

public class TransactionEvents {

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PaymentInitiatedEvent {
        private Long transactionId;
        private Long senderUserId;
        private Long receiverUserId;
        private BigDecimal amount;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FraudCheckResultEvent {
        private Long transactionId;
        private boolean approved;
        private String reason;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TransactionCompletedEvent {
        private Long transactionId;
        private Long senderUserId;
        private Long receiverUserId;
        private BigDecimal amount;
    }
}
