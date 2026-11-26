package org.delcom.ifs25043springbootcashflow.domain.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransactionTypeFilterTest {

    @Test
    void exposesIndonesianLabels() {
        for (TransactionTypeFilter filter : TransactionTypeFilter.values()) {
            assertEquals(filter.getLabel(), filter.toString());
        }
        assertEquals("Semua Tipe", TransactionTypeFilter.ALL.getLabel());
        assertEquals("Pemasukan", TransactionTypeFilter.INCOME.getLabel());
        assertEquals("Pengeluaran", TransactionTypeFilter.EXPENSE.getLabel());
    }

    @Test
    void matchesOnlySelectedTransactionType() {
        Transaction income = transaction(TransactionType.INCOME);
        Transaction expense = transaction(TransactionType.EXPENSE);

        assertTrue(TransactionTypeFilter.ALL.matches(income));
        assertTrue(TransactionTypeFilter.ALL.matches(expense));
        assertTrue(TransactionTypeFilter.INCOME.matches(income));
        assertFalse(TransactionTypeFilter.INCOME.matches(expense));
        assertTrue(TransactionTypeFilter.EXPENSE.matches(expense));
        assertFalse(TransactionTypeFilter.EXPENSE.matches(income));
    }

    private Transaction transaction(TransactionType type) {
        return new Transaction(1, 1, "Transaksi", 1000, type, null, LocalDateTime.now());
    }
}
