package com.coinflow.wallet.service;

import com.coinflow.wallet.entity.Wallet;
import com.coinflow.wallet.repository.WalletRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class WalletService {

    @Autowired
    private WalletRepository walletRepository;

    public Wallet createWallet(Long userId) {
        try {
            return walletRepository.findByUserId(userId)
                    .orElseGet(() -> {
                        Wallet wallet = Wallet.builder()
                                .userId(userId)
                                .balance(BigDecimal.ZERO)
                                .build();
                        return walletRepository.save(wallet);
                    });
        } catch (Exception e) {
            // Fallback: try to fetch again if save failed (e.g. race condition)
            return walletRepository.findByUserId(userId)
                    .orElseThrow(
                            () -> new RuntimeException("Failed to create or retrieve wallet for user: " + userId, e));
        }
    }

    public Wallet getWallet(Long userId) {
        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Wallet not found for user: " + userId));
    }

    @Transactional
    public Wallet deposit(Long userId, BigDecimal amount) {
        // Simple retry logic could be added here or at controller level
        return processDeposit(userId, amount);
    }

    private Wallet processDeposit(Long userId, BigDecimal amount) {
        Wallet wallet = getWallet(userId);
        wallet.setBalance(wallet.getBalance().add(amount));
        return walletRepository.save(wallet);
    }

    @Transactional
    public Wallet withdraw(Long userId, BigDecimal amount) {
        Wallet wallet = getWallet(userId);
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient funds");
        }
        wallet.setBalance(wallet.getBalance().subtract(amount));
        return walletRepository.save(wallet);
    }
}
