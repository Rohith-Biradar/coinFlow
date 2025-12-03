package com.coinflow.fraud.listener;

import com.coinflow.fraud.event.FraudEvents;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Slf4j
public class FraudListener {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    @KafkaListener(topics = "payment_initiated", groupId = "fraud-group")
    public void handlePaymentInitiated(FraudEvents.PaymentInitiatedEvent event) {
        log.info("Received payment initiated event: {}", event);

        boolean approved = true;
        String reason = "Approved";

        // Simple Rule: Amount > 10000 is rejected
        if (event.getAmount().compareTo(new BigDecimal("10000")) > 0) {
            approved = false;
            reason = "Amount exceeds limit";
        }

        // Simple Rule: Sender == Receiver
        if (event.getSenderUserId().equals(event.getReceiverUserId())) {
            approved = false;
            reason = "Sender and Receiver cannot be the same";
        }

        FraudEvents.FraudCheckResultEvent result = new FraudEvents.FraudCheckResultEvent(
                event.getTransactionId(),
                approved,
                reason
        );

        log.info("Fraud check result: {}", result);
        kafkaTemplate.send("fraud_result", result);
    }
}
