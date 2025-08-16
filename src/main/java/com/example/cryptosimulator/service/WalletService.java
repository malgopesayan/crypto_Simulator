package com.example.cryptosimulator.service;

import com.example.cryptosimulator.model.Wallet;
import com.example.cryptosimulator.util.CryptoUtil;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class WalletService {

    private final Map<String, Wallet> wallets = new ConcurrentHashMap<>();

    public Wallet createWallet(double initialBalance) {
        var kp = CryptoUtil.generateKeyPair();
        String pub = CryptoUtil.toBase64(kp.getPublic());
        String priv = CryptoUtil.toBase64(kp.getPrivate());
        Wallet w = new Wallet(pub, priv, initialBalance);
        wallets.put(pub, w);
        return w;
    }

    public Wallet getWallet(String publicKey) {
        return wallets.get(publicKey);
    }

    public double getBalance(String publicKey) {
        Wallet w = wallets.get(publicKey);
        return w == null ? 0.0 : w.getBalance();
    }

    public void adjustBalance(String publicKey, double delta) {
        Wallet w = wallets.computeIfAbsent(publicKey, k -> new Wallet(publicKey, "", 0.0));
        w.setBalance(w.getBalance() + delta);
    }

    public Map<String, Wallet> getAll() {
        return wallets;
    }
}
