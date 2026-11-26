package org.delcom.ifs25043springbootcashflow.domain.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AiGeneratedTransactionTest {

    @Test
    void normalizesDescriptionAndKeepsAmountAndType() {
        AiGeneratedTransaction item = new AiGeneratedTransaction("  Gaji Bulanan  ", 5000000, TransactionType.INCOME);

        assertEquals("Gaji Bulanan", item.description());
        assertEquals(5000000, item.amount());
        assertEquals(TransactionType.INCOME, item.type());
        assertNotNull(item.toString());
        assertEquals(item, new AiGeneratedTransaction("Gaji Bulanan", 5000000, TransactionType.INCOME));
        assertEquals(item.hashCode(), new AiGeneratedTransaction("Gaji Bulanan", 5000000, TransactionType.INCOME).hashCode());
    }

    @Test
    void rejectsBlankDescription() {
        assertThrows(IllegalArgumentException.class,
                () -> new AiGeneratedTransaction(null, 1000, TransactionType.INCOME));
        assertThrows(IllegalArgumentException.class,
                () -> new AiGeneratedTransaction("   ", 1000, TransactionType.INCOME));
    }

    @Test
    void rejectsNonPositiveAmount() {
        assertThrows(IllegalArgumentException.class,
                () -> new AiGeneratedTransaction("Makan", 0, TransactionType.EXPENSE));
        assertThrows(IllegalArgumentException.class,
                () -> new AiGeneratedTransaction("Makan", -1, TransactionType.EXPENSE));
    }

    @Test
    void rejectsNullType() {
        assertThrows(IllegalArgumentException.class,
                () -> new AiGeneratedTransaction("Makan", 1000, null));
    }
}
