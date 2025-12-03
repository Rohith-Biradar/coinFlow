package com.coinflow.ledger.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionCompletedEvent {
    private Long transactionId;
    private Long senderUserId;
    private Long receiverUserId;
    private BigDecimal amount;
}
