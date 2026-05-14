package com.kelompok5.SIMAS.model;

public class Wallet {
    private String id;
    private String nama;
    private String ikon;
    private double saldoAwal;

    public Wallet(String id, String nama, String ikon, double saldoAwal) {
        this.id = id;
        this.nama = nama;
        this.ikon = ikon;
        this.saldoAwal = saldoAwal;
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public String getIkon() { return ikon; }
    public double getSaldoAwal() { return saldoAwal; }

    public void setNama(String nama) { this.nama = nama; }
    public void setIkon(String ikon) { this.ikon = ikon; }
    public void setSaldoAwal(double saldoAwal) { this.saldoAwal = saldoAwal; }
}