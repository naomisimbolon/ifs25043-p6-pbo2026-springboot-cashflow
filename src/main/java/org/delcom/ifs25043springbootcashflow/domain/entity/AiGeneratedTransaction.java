package org.delcom.ifs25043springbootcashflow.domain.entity;

/**
 * Hasil generasi AI sebelum disimpan sebagai {@link Transaction}.
 * Record ini hanya berada di domain: tidak tahu HTTP, Vaadin, maupun JDBC.
 */
public record AiGeneratedTransaction(String description, long amount, TransactionType type) {

    /** Validasi dan normalisasi data hasil AI. */
    public AiGeneratedTransaction {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Keterangan transaksi AI tidak boleh kosong");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Jumlah transaksi AI harus lebih besar dari 0");
        }
        if (type == null) {
            throw new IllegalArgumentException("Tipe transaksi AI tidak boleh kosong");
        }
        description = description.trim();
    }
}
