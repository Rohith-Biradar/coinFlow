package com.coinflow.transaction.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@FeignClient(name = "wallet-service", url = "${wallet-service.url}/wallet")
public interface WalletClient {

    @PostMapping("/{userId}/deposit")
    void deposit(@PathVariable("userId") Long userId, @RequestParam("amount") BigDecimal amount);

    @PostMapping("/{userId}/withdraw")
    void withdraw(@PathVariable("userId") Long userId, @RequestParam("amount") BigDecimal amount);
}
