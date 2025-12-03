package com.coinflow.transaction.entity;

public enum TransactionStatus {
    CREATED,
    FRAUD_CHECK,
    FRAUD_APPROVED,
    FRAUD_REJECTED,
    DEBIT_SENDER,
    CREDIT_RECEIVER,
    COMPLETED,
    FAILED
}
