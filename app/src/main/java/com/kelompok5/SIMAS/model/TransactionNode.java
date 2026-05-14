package com.kelompok5.SIMAS.model;

public class TransactionNode {
    public Transaction data;
    public TransactionNode prev;
    public TransactionNode next;

    public TransactionNode(Transaction data) {
        this.data = data;
        this.prev = null;
        this.next = null;
    }
}