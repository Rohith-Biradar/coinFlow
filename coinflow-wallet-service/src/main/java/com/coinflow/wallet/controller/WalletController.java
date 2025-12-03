package com.coinflow.wallet.controller;

import com.coinflow.wallet.entity.Wallet;
import com.coinflow.wallet.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/wallet")
public class WalletController {

    @Autowired
    private WalletService walletService;

    @PostMapping("/{userId}/create")
    public ResponseEntity<Wallet> createWallet(@PathVariable("userId") Long userId) {
        return ResponseEntity.ok(walletService.createWallet(userId));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<Wallet> getWallet(@PathVariable("userId") Long userId) {
        return ResponseEntity.ok(walletService.getWallet(userId));
    }

    @PostMapping("/{userId}/deposit")
    public ResponseEntity<Wallet> deposit(@PathVariable("userId") Long userId, @RequestParam("amount") BigDecimal amount) {
        return ResponseEntity.ok(walletService.deposit(userId, amount));
    }

    @PostMapping("/{userId}/withdraw")
    public ResponseEntity<Wallet> withdraw(@PathVariable("userId") Long userId, @RequestParam("amount") BigDecimal amount) {
        return ResponseEntity.ok(walletService.withdraw(userId, amount));
    }
}
