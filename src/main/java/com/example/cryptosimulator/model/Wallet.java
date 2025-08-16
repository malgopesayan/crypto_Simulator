package com.example.cryptosimulator.model;

public class Wallet {
    private String publicKey;  // base64
    private String privateKey; // base64
    private double balance;

    public Wallet() {}

    public Wallet(String publicKey, String privateKey, double balance) {
        this.publicKey = publicKey;
        this.privateKey = privateKey;
        this.balance = balance;
    }

    public String getPublicKey() { return publicKey; }
    public void setPublicKey(String publicKey) { this.publicKey = publicKey; }
    public String getPrivateKey() { return privateKey; }
    public void setPrivateKey(String privateKey) { this.privateKey = privateKey; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
}
