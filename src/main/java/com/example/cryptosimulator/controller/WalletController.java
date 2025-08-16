package com.example.cryptosimulator.controller;

import com.example.cryptosimulator.model.Wallet;
import com.example.cryptosimulator.service.WalletService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequestMapping("/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping("/create")
    public ResponseEntity<Wallet> create(@RequestParam(defaultValue = "100.0") double initialBalance) {
        return ResponseEntity.ok(walletService.createWallet(initialBalance));
    }

    @GetMapping("/{publicKey}/balance")
    public ResponseEntity<Double> balance(@PathVariable String publicKey) {
        return ResponseEntity.ok(walletService.getBalance(publicKey));
    }

    @GetMapping("/all")
    public ResponseEntity<Collection<Wallet>> getAllWallets() {
        return ResponseEntity.ok(walletService.getAll().values());
    }
}