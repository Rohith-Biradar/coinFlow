package com.coinflow.transaction;

import com.coinflow.transaction.client.WalletClient;
import com.coinflow.transaction.dto.TransactionDto;
import com.coinflow.transaction.entity.TransactionStatus;
import com.coinflow.transaction.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@SpringBootTest
public class TransactionSagaTest {

    @Autowired
    private TransactionService transactionService;

    @MockBean
    private WalletClient walletClient;

    @Test
    public void testSuccessfulTransaction() {
        // Setup
        TransactionDto.TransactionRequest request = new TransactionDto.TransactionRequest(
                1L, 2L, new BigDecimal("50.00"), UUID.randomUUID().toString()
        );

        // Mock Wallet Client success
        doNothing().when(walletClient).withdraw(any(), any());
        doNothing().when(walletClient).deposit(any(), any());

        // Execute
        TransactionDto.TransactionResponse response = transactionService.initiateTransaction(request);

        // Verify
        assertEquals(TransactionStatus.COMPLETED, response.getStatus());
        verify(walletClient).withdraw(eq(1L), eq(new BigDecimal("50.00")));
        verify(walletClient).deposit(eq(2L), eq(new BigDecimal("50.00")));
    }

    @Test
    public void testFailedCreditRefundsSender() {
        // Setup
        TransactionDto.TransactionRequest request = new TransactionDto.TransactionRequest(
                1L, 2L, new BigDecimal("50.00"), UUID.randomUUID().toString()
        );

        // Mock Wallet Client: Withdraw success, Deposit fail
        doNothing().when(walletClient).withdraw(any(), any());
        doThrow(new RuntimeException("Receiver wallet not found")).when(walletClient).deposit(eq(2L), any());
        doNothing().when(walletClient).deposit(eq(1L), any()); // Refund success

        // Execute
        TransactionDto.TransactionResponse response = transactionService.initiateTransaction(request);

        // Verify
        assertEquals(TransactionStatus.FAILED, response.getStatus());
        verify(walletClient).withdraw(eq(1L), eq(new BigDecimal("50.00")));
        verify(walletClient).deposit(eq(2L), eq(new BigDecimal("50.00"))); // Failed call
        verify(walletClient).deposit(eq(1L), eq(new BigDecimal("50.00"))); // Refund call
    }
}
