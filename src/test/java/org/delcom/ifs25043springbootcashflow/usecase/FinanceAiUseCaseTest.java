package org.delcom.ifs25043springbootcashflow.usecase;

import org.delcom.ifs25043springbootcashflow.adapter.ai.InMemoryFinanceAiService;
import org.delcom.ifs25043springbootcashflow.adapter.repository.TransactionRepository;
import org.delcom.ifs25043springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25043springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25043springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25043springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25043springbootcashflow.domain.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FinanceAiUseCaseTest {

    private TransactionRepository repository;
    private InMemoryFinanceAiService aiService;
    private FinanceAiUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new TransactionRepository();
        aiService = new InMemoryFinanceAiService();
        useCase = new FinanceAiUseCase(aiService, repository);
    }

    @Test
    void generateTrimsPromptAndReturnsAiItems() throws Exception {
        List<AiGeneratedTransaction> items = useCase.generateTransactions("  Gaji  ");

        assertEquals(2, items.size());
        assertEquals("Transaksi AI 1: Gaji", items.get(0).description());
        assertEquals(25000, items.get(0).amount());
        assertEquals(TransactionType.INCOME, items.get(0).type());
        assertEquals(TransactionType.EXPENSE, items.get(1).type());
    }

    @Test
    void generateRejectsBlankPrompt() {
        assertThrows(ValidationException.class, () -> useCase.generateTransactions(null));
        assertThrows(ValidationException.class, () -> useCase.generateTransactions("   "));
    }

    @Test
    void generatePropagatesDomainFailure() {
        aiService.setSimulateFailure(true);
        assertThrows(DomainException.class, () -> useCase.generateTransactions("Prompt"));
    }

    @Test
    void saveGeneratedTransactionsPersistsBothTypes() throws Exception {
        List<Transaction> saved = useCase.saveGeneratedTransactions(1, List.of(
                new AiGeneratedTransaction("Gaji", 5000000, TransactionType.INCOME),
                new AiGeneratedTransaction("Sewa", 1500000, TransactionType.EXPENSE)
        ));

        assertEquals(2, saved.size());
        assertEquals(TransactionType.INCOME, saved.get(0).getType());
        assertEquals(TransactionType.EXPENSE, saved.get(1).getType());
        assertEquals(2, repository.findByUserId(1).size());
        assertEquals(5000000, repository.findByUserId(1).stream()
                .filter(item -> item.getType() == TransactionType.INCOME)
                .mapToLong(Transaction::getAmount).sum());
        assertTrue(saved.stream().allMatch(item -> item.getProofPath() == null));
    }

    @Test
    void saveRejectsNullAndEmptyItems() {
        assertThrows(ValidationException.class, () -> useCase.saveGeneratedTransactions(1, null));
        assertThrows(ValidationException.class, () -> useCase.saveGeneratedTransactions(1, List.of()));
    }
}
