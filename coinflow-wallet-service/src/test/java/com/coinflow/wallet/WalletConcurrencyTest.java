package com.coinflow.wallet;

import com.coinflow.wallet.entity.Wallet;
import com.coinflow.wallet.repository.WalletRepository;
import com.coinflow.wallet.service.WalletService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class WalletConcurrencyTest {

    @Autowired
    private WalletService walletService;

    @Autowired
    private WalletRepository walletRepository;

    @Test
    public void testConcurrentWithdrawals() throws InterruptedException {
        // Setup
        Long userId = 100L;
        Wallet wallet = walletService.createWallet(userId);
        walletService.deposit(userId, new BigDecimal("100.00"));

        int numberOfThreads = 10;
        ExecutorService service = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch latch = new CountDownLatch(numberOfThreads);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        for (int i = 0; i < numberOfThreads; i++) {
            service.execute(() -> {
                try {
                    walletService.withdraw(userId, new BigDecimal("10.00"));
                    successCount.incrementAndGet();
                } catch (ObjectOptimisticLockingFailureException e) {
                    failCount.incrementAndGet();
                } catch (Exception e) {
                    // Other exceptions
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();

        // Verify
        Wallet updatedWallet = walletService.getWallet(userId);
        System.out.println("Success count: " + successCount.get());
        System.out.println("Fail count: " + failCount.get());
        System.out.println("Final Balance: " + updatedWallet.getBalance());
        
        // We expect some failures due to optimistic locking, but balance should be consistent with successes
        BigDecimal expectedBalance = new BigDecimal("100.00").subtract(new BigDecimal("10.00").multiply(new BigDecimal(successCount.get())));
        assertEquals(0, updatedWallet.getBalance().compareTo(expectedBalance));
    }
}
