package com.coinflow.ledger.listener;

import com.coinflow.ledger.entity.LedgerEntry;
import com.coinflow.ledger.event.TransactionCompletedEvent;
import com.coinflow.ledger.repository.LedgerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class LedgerListener {

    @Autowired
    private LedgerRepository ledgerRepository;

    @KafkaListener(topics = "transaction_completed", groupId = "ledger-group")
    @Transactional
    public void handleTransactionCompleted(TransactionCompletedEvent event) {
        log.info("Received transaction completed event: {}", event);

        // 1. Debit Entry for Sender
        LedgerEntry debitEntry = LedgerEntry.builder()
                .transactionId(event.getTransactionId())
                .userId(event.getSenderUserId())
                .amount(event.getAmount())
                .type(LedgerEntry.EntryType.DEBIT)
                .build();
        ledgerRepository.save(debitEntry);

        // 2. Credit Entry for Receiver
        LedgerEntry creditEntry = LedgerEntry.builder()
                .transactionId(event.getTransactionId())
                .userId(event.getReceiverUserId())
                .amount(event.getAmount())
                .type(LedgerEntry.EntryType.CREDIT)
                .build();
        ledgerRepository.save(creditEntry);

        log.info("Ledger entries created for transaction: {}", event.getTransactionId());
    }
}
