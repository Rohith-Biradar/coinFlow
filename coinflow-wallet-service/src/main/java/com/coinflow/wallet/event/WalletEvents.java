package com.coinflow.wallet.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

public class WalletEvents {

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
    public static class TransactionCompletedEvent {
        private Long transactionId;
        private Long senderUserId;
        private Long receiverUserId;
        private BigDecimal amount;
    }
}
