package com.example.cryptosimulator.controller;

import com.example.cryptosimulator.model.Transaction;
import com.example.cryptosimulator.service.BlockchainService;
import com.example.cryptosimulator.service.TransactionService;
import com.example.cryptosimulator.service.WalletService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transaction")
public class TransactionController {

    private final TransactionService transactionService;
    private final BlockchainService blockchainService;
    private final WalletService walletService;

    public TransactionController(TransactionService transactionService, BlockchainService blockchainService, WalletService walletService) {
        this.transactionService = transactionService;
        this.blockchainService = blockchainService;
        this.walletService = walletService;
    }

    public static class SendRequest {
        public String senderPublicKey;
        public String senderPrivateKey;
        public String receiverPublicKey;
        public double amount;
    }

    @PostMapping("/send")
    public ResponseEntity<?> send(@RequestBody SendRequest req) {
        if (req.senderPublicKey.equals(req.receiverPublicKey)) {
            return ResponseEntity.badRequest().body("Sender and receiver cannot be the same.");
        }

        // --- NEW, MORE REALISTIC BALANCE CHECK ---
        double confirmedBalance = walletService.getBalance(req.senderPublicKey);
        double pendingSentAmount = blockchainService.getPendingSentAmount(req.senderPublicKey);
        double effectiveBalance = confirmedBalance - pendingSentAmount;

        if (effectiveBalance < req.amount) {
            return ResponseEntity.badRequest().body("Insufficient funds. Your effective balance (confirmed - pending) is " + effectiveBalance);
        }
        // --- END OF NEW CHECK ---

        Transaction tx = transactionService.createSignedTx(req.senderPublicKey, req.receiverPublicKey, req.amount, req.senderPrivateKey);
        if (!transactionService.validateTransaction(tx)) {
            return ResponseEntity.badRequest().body("Invalid transaction/signature");
        }

        // --- REMOVED ---
        // We NO LONGER adjust balances here. This happens during mining now.
        // walletService.adjustBalance(req.senderPublicKey, -req.amount);
        // walletService.adjustBalance(req.receiverPublicKey, req.amount);

        blockchainService.addTransaction(tx);
        return ResponseEntity.ok(tx);
    }
}