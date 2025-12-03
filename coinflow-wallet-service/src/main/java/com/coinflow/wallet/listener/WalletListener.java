package com.coinflow.wallet.listener;

import com.coinflow.wallet.event.WalletEvents;
import com.coinflow.wallet.repository.WalletRepository;
import com.coinflow.wallet.entity.Wallet;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Slf4j
public class WalletListener {

    @Autowired
    private WalletRepository walletRepository;

    @KafkaListener(topics = "payment_initiated", groupId = "wallet-group")
    @Transactional
    public void handlePaymentInitiated(WalletEvents.PaymentInitiatedEvent event) {
        log.info("Received payment initiated event: {}", event);

        Wallet senderWallet = walletRepository.findByUserId(event.getSenderUserId())
                .orElseThrow(() -> new RuntimeException("Sender wallet not found"));

        if (senderWallet.getBalance().compareTo(event.getAmount()) < 0) {
            log.error("Insufficient funds for user {}", event.getSenderUserId());
            // In a real saga, we would send a failure event here
            return;
        }

        // senderWallet.setBalance(senderWallet.getBalance().subtract(event.getAmount()));
        // walletRepository.save(senderWallet);
        // log.info("Deducted {} from user {}", event.getAmount(),
        // event.getSenderUserId());
        log.info("Payment initiated event received. Waiting for Saga orchestration to perform deduction.");
    }
}
