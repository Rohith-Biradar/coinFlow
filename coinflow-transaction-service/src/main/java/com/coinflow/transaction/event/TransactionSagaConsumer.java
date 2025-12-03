package com.coinflow.transaction.event;

import com.coinflow.transaction.client.WalletClient;
import com.coinflow.transaction.entity.Transaction;
import com.coinflow.transaction.entity.TransactionStatus;
import com.coinflow.transaction.repository.TransactionRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class TransactionSagaConsumer {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private WalletClient walletClient;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = "fraud_result", groupId = "transaction-group")
    @Transactional
    public void handleFraudResult(TransactionEvents.FraudCheckResultEvent event) {
        log.info("Received fraud result: {}", event);
        
        Transaction transaction = transactionRepository.findById(event.getTransactionId())
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + event.getTransactionId()));

        if (!event.isApproved()) {
            transaction.setStatus(TransactionStatus.FRAUD_REJECTED);
            transaction.setFailureReason(event.getReason());
            transactionRepository.save(transaction);
            return;
        }

        transaction.setStatus(TransactionStatus.FRAUD_APPROVED);
        transactionRepository.save(transaction);

        // Continue SAGA: Wallet Operations
        processWalletOperations(transaction);
    }

    private void processWalletOperations(Transaction transaction) {
        // 2. Debit Sender
        transaction.setStatus(TransactionStatus.DEBIT_SENDER);
        transactionRepository.save(transaction);
        try {
            walletClient.withdraw(transaction.getSenderUserId(), transaction.getAmount());
        } catch (Exception e) {
            transaction.setStatus(TransactionStatus.FAILED);
            transaction.setFailureReason("Debit failed: " + e.getMessage());
            transactionRepository.save(transaction);
            return;
        }

        // 3. Credit Receiver
        transaction.setStatus(TransactionStatus.CREDIT_RECEIVER);
        transactionRepository.save(transaction);
        try {
            walletClient.deposit(transaction.getReceiverUserId(), transaction.getAmount());
        } catch (Exception e) {
            // COMPENSATING TRANSACTION: Refund Sender
            try {
                walletClient.deposit(transaction.getSenderUserId(), transaction.getAmount());
                transaction.setStatus(TransactionStatus.FAILED);
                transaction.setFailureReason("Credit failed, sender refunded. Error: " + e.getMessage());
            } catch (Exception ex) {
                transaction.setStatus(TransactionStatus.FAILED);
                transaction.setFailureReason("CRITICAL: Credit failed AND Refund failed! Manual intervention needed. " + ex.getMessage());
            }
            transactionRepository.save(transaction);
            return;
        }

        // 4. Completed
        transaction.setStatus(TransactionStatus.COMPLETED);
        transactionRepository.save(transaction);

        // Publish Transaction Completed Event
        TransactionEvents.TransactionCompletedEvent completedEvent = new TransactionEvents.TransactionCompletedEvent(
                transaction.getId(),
                transaction.getSenderUserId(),
                transaction.getReceiverUserId(),
                transaction.getAmount()
        );
        kafkaTemplate.send("transaction_completed", completedEvent);
    }
}
