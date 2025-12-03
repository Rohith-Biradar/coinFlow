package com.coinflow.transaction.service;

import com.coinflow.transaction.client.WalletClient;
import com.coinflow.transaction.dto.TransactionDto;
import com.coinflow.transaction.entity.Transaction;
import com.coinflow.transaction.entity.TransactionStatus;
import com.coinflow.transaction.event.TransactionEvents;
import com.coinflow.transaction.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public TransactionDto.TransactionResponse initiateTransaction(TransactionDto.TransactionRequest request) {
        // Idempotency Check
        if (request.getIdempotencyKey() != null) {
            var existing = transactionRepository.findByIdempotencyKey(request.getIdempotencyKey());
            if (existing.isPresent()) {
                Transaction t = existing.get();
                return new TransactionDto.TransactionResponse(t.getId(), t.getStatus(), t.getFailureReason());
            }
        }

        Transaction transaction = Transaction.builder()
                .senderUserId(request.getSenderUserId())
                .receiverUserId(request.getReceiverUserId())
                .amount(request.getAmount())
                .status(TransactionStatus.CREATED)
                .idempotencyKey(request.getIdempotencyKey())
                .build();

        transaction = transactionRepository.save(transaction);

        // Publish Event for Async SAGA
        TransactionEvents.PaymentInitiatedEvent event = new TransactionEvents.PaymentInitiatedEvent(
                transaction.getId(),
                transaction.getSenderUserId(),
                transaction.getReceiverUserId(),
                transaction.getAmount());
        kafkaTemplate.send("payment_initiated", event);

        return new TransactionDto.TransactionResponse(transaction.getId(), transaction.getStatus(),
                transaction.getFailureReason());
    }

    public TransactionDto.TransactionResponse getTransaction(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + id));
        return new TransactionDto.TransactionResponse(transaction.getId(), transaction.getStatus(),
                transaction.getFailureReason());
    }
}
