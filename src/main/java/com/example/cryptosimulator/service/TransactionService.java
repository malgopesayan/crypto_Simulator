package com.example.cryptosimulator.service;

import com.example.cryptosimulator.model.Transaction;
import com.example.cryptosimulator.util.CryptoUtil;
import org.springframework.stereotype.Service;

@Service
public class TransactionService {

    public boolean validateTransaction(Transaction tx) {
        if (tx.getAmount() <= 0) return false;
        if ("SYSTEM".equals(tx.getSenderPublicKey())) return true; // mining reward
        String data = tx.getSenderPublicKey() + tx.getReceiverPublicKey() + tx.getAmount();
        return CryptoUtil.verify(data, tx.getSignature(), tx.getSenderPublicKey());
    }

    public Transaction createSignedTx(String senderPub, String receiverPub, double amount, String senderPriv) {
        String data = senderPub + receiverPub + amount;
        String sig = CryptoUtil.sign(data, senderPriv);
        return new Transaction(senderPub, receiverPub, amount, sig);
    }
}
