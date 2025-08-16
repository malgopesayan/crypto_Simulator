package com.example.cryptosimulator.service;

import com.example.cryptosimulator.model.Block;
import com.example.cryptosimulator.model.Transaction;
import com.example.cryptosimulator.util.CryptoUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class BlockchainService {

    private final List<Block> chain = new ArrayList<>();
    private final List<Transaction> pendingTransactions = new ArrayList<>();
    private final WalletService walletService;

    @Value("${cryptosim.difficulty:4}")
    private int difficulty;

    @Value("${cryptosim.miningReward:10.0}")
    private double miningReward;

    public BlockchainService(WalletService walletService) {
        this.walletService = walletService;

        Block genesis = new Block(0, System.currentTimeMillis(), new ArrayList<>(), "0");
        genesis.setHash(calculateHash(genesis));
        chain.add(genesis);
    }

    public synchronized void addTransaction(Transaction tx) {
        pendingTransactions.add(tx);
    }

    // --- NEW HELPER METHOD ---
    // Calculates the total amount a sender has committed in pending transactions
    public synchronized double getPendingSentAmount(String senderPublicKey) {
        double total = 0.0;
        for (Transaction tx : pendingTransactions) {
            if (tx.getSenderPublicKey() != null && tx.getSenderPublicKey().equals(senderPublicKey)) {
                total += tx.getAmount();
            }
        }
        return total;
    }

    // --- LOGIC MOVED HERE ---
    // Balances are now ONLY adjusted during mining.
    public synchronized Block minePendingTransactions(String minerPublicKey) {
        // Grab all pending transactions for this new block
        List<Transaction> blockTxs = new ArrayList<>(pendingTransactions);

        // --- NEW LOGIC ---
        // Process the balance changes for every transaction being mined
        for (Transaction tx : blockTxs) {
            // Check for null sender, although real transactions shouldn't have one
            if (tx.getSenderPublicKey() != null && !tx.getSenderPublicKey().equals("SYSTEM")) {
                walletService.adjustBalance(tx.getSenderPublicKey(), -tx.getAmount());
                walletService.adjustBalance(tx.getReceiverPublicKey(), tx.getAmount());
            }
        }
        // --- END OF NEW LOGIC ---

        // Now, handle the mining reward and clear the pending pool
        walletService.adjustBalance(minerPublicKey, miningReward);
        Transaction reward = new Transaction("SYSTEM", minerPublicKey, miningReward, "");
        blockTxs.add(reward);
        pendingTransactions.clear();

        // Create, mine, and add the new block to the chain
        Block lastBlock = chain.get(chain.size() - 1);
        Block newBlock = new Block(chain.size(), System.currentTimeMillis(), blockTxs, lastBlock.getHash());
        mineBlock(newBlock);
        chain.add(newBlock);
        return newBlock;
    }

    // ... (rest of the file is unchanged) ...
    public String calculateHash(Block block) {
        StringBuilder txData = new StringBuilder();
        for (Transaction t : block.getTransactions()) {
            txData.append(t.getSenderPublicKey()).append(t.getReceiverPublicKey()).append(t.getAmount()).append(t.getSignature());
        }
        String data = block.getIndex() + String.valueOf(block.getTimestamp()) + txData + block.getPreviousHash() + block.getNonce();
        return CryptoUtil.sha256(data);
    }

    public void mineBlock(Block block) {
        String targetPrefix = "0".repeat(difficulty);
        String hash = calculateHash(block);
        block.setHash(hash);
        while (!hash.startsWith(targetPrefix)) {
            block.setNonce(block.getNonce() + 1);
            hash = calculateHash(block);
            block.setHash(hash);
        }
    }

    public List<Block> getChain() { return chain; }
    public List<Transaction> getPendingTransactions() { return pendingTransactions; }

    public boolean isChainValid() {
        for (int i = 1; i < chain.size(); i++) {
            Block current = chain.get(i);
            Block previous = chain.get(i - 1);
            if (!current.getHash().equals(calculateHash(current))) return false;
            if (!current.getPreviousHash().equals(previous.getHash())) return false;
            for (Transaction t : current.getTransactions()) {
                if (!t.getSenderPublicKey().equals("SYSTEM")) {
                    String data = t.getSenderPublicKey() + t.getReceiverPublicKey() + t.getAmount();
                    if (!com.example.cryptosimulator.util.CryptoUtil.verify(data, t.getSignature(), t.getSenderPublicKey())) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}