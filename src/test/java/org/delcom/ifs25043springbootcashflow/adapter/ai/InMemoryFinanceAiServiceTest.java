package org.delcom.ifs25043springbootcashflow.adapter.ai;

import org.delcom.ifs25043springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25043springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25043springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25043springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InMemoryFinanceAiServiceTest {

    @Test
    void returnsTwoDeterministicTransactionsByDefault() throws Exception {
        InMemoryFinanceAiService service = new InMemoryFinanceAiService();

        List<AiGeneratedTransaction> items = service.generateTransactions("  Catatan  ");

        assertEquals(2, items.size());
        assertEquals("Transaksi AI 1: Catatan", items.get(0).description());
        assertEquals("Transaksi AI 2: Catatan", items.get(1).description());
        assertEquals(TransactionType.INCOME, items.get(0).type());
        assertEquals(TransactionType.EXPENSE, items.get(1).type());
    }

    @Test
    void usesCannedResponsesFromConstructor() throws Exception {
        InMemoryFinanceAiService service = new InMemoryFinanceAiService(List.of(
                new AiGeneratedTransaction("Gaji", 1000, TransactionType.INCOME)
        ));

        List<AiGeneratedTransaction> items = service.generateTransactions("Prompt");
        assertEquals(1, items.size());
        assertEquals("Gaji", items.get(0).description());
    }

    @Test
    void acceptsNullDefaultResponses() throws Exception {
        InMemoryFinanceAiService service = new InMemoryFinanceAiService(null);
        assertEquals(2, service.generateTransactions("Prompt").size());
    }

    @Test
    void addCannedResponseOverridesDefaults() throws Exception {
        InMemoryFinanceAiService service = new InMemoryFinanceAiService();
        service.addCannedResponse("Makan", 25000, TransactionType.EXPENSE);

        List<AiGeneratedTransaction> items = service.generateTransactions("Prompt");
        assertEquals(1, items.size());
        assertEquals("Makan", items.get(0).description());
        assertEquals(25000, items.get(0).amount());
        assertEquals(TransactionType.EXPENSE, items.get(0).type());
    }

    @Test
    void rejectsBlankPrompt() {
        InMemoryFinanceAiService service = new InMemoryFinanceAiService();
        assertThrows(ValidationException.class, () -> service.generateTransactions(null));
        assertThrows(ValidationException.class, () -> service.generateTransactions("  "));
    }

    @Test
    void canSimulateFailure() {
        InMemoryFinanceAiService service = new InMemoryFinanceAiService();
        service.setSimulateFailure(true);
        assertThrows(DomainException.class, () -> service.generateTransactions("Prompt"));
    }
}
