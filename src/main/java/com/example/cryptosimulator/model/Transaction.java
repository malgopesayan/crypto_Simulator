package com.example.cryptosimulator.model;

public class Transaction {
    private String senderPublicKey;   // base64
    private String receiverPublicKey; // base64
    private double amount;
    private String signature;         // base64

    public Transaction() {}

    public Transaction(String senderPublicKey, String receiverPublicKey, double amount, String signature) {
        this.senderPublicKey = senderPublicKey;
        this.receiverPublicKey = receiverPublicKey;
        this.amount = amount;
        this.signature = signature;
    }

    public String getSenderPublicKey() { return senderPublicKey; }
    public void setSenderPublicKey(String senderPublicKey) { this.senderPublicKey = senderPublicKey; }
    public String getReceiverPublicKey() { return receiverPublicKey; }
    public void setReceiverPublicKey(String receiverPublicKey) { this.receiverPublicKey = receiverPublicKey; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getSignature() { return signature; }
    public void setSignature(String signature) { this.signature = signature; }
}
