package com.coinflow.transaction.controller;

import com.coinflow.transaction.dto.TransactionDto;
import com.coinflow.transaction.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @PostMapping
    public ResponseEntity<TransactionDto.TransactionResponse> initiateTransaction(
            @RequestBody TransactionDto.TransactionRequest request) {
        return ResponseEntity.ok(transactionService.initiateTransaction(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionDto.TransactionResponse> getTransaction(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.getTransaction(id));
    }
}
