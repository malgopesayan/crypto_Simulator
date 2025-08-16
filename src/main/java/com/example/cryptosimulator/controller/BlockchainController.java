package com.example.cryptosimulator.controller;

import com.example.cryptosimulator.model.Block;
import com.example.cryptosimulator.service.BlockchainService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/blockchain")
public class BlockchainController {

    private final BlockchainService blockchainService;

    public BlockchainController(BlockchainService blockchainService) {
        this.blockchainService = blockchainService;
    }

    @GetMapping
    public ResponseEntity<List<Block>> chain() {
        return ResponseEntity.ok(blockchainService.getChain());
    }

    @GetMapping("/pending")
    public ResponseEntity<?> pending() {
        return ResponseEntity.ok(blockchainService.getPendingTransactions());
    }

    @PostMapping("/mine")
    public ResponseEntity<Block> mine(@RequestParam String minerPublicKey) {
        Block mined = blockchainService.minePendingTransactions(minerPublicKey);
        return ResponseEntity.ok(mined);
    }

    @GetMapping("/validate")
    public ResponseEntity<Boolean> validate() {
        return ResponseEntity.ok(blockchainService.isChainValid());
    }
}
