package org.delcom.ifs25043springbootcashflow.domain.entity;

/**
 * Filter tipe transaksi pada daftar cashflow.
 * ALL tidak menyaring data, sedangkan INCOME/EXPENSE hanya menerima tipe tertentu.
 */
public enum TransactionTypeFilter {
    /** Tampilkan semua transaksi. */
    ALL("Semua Tipe"),

    /** Hanya tampilkan pemasukan. */
    INCOME("Pemasukan"),

    /** Hanya tampilkan pengeluaran. */
    EXPENSE("Pengeluaran");

    private final String label;

    TransactionTypeFilter(String label) {
        this.label = label;
    }

    /** Label berbahasa Indonesia untuk ditampilkan di UI. */
    public String getLabel() {
        return label;
    }

    /** Menentukan apakah transaksi lolos filter ini. */
    public boolean matches(Transaction transaction) {
        return this == ALL || name().equals(transaction.getType().name());
    }

    @Override
    public String toString() {
        return label;
    }
}
