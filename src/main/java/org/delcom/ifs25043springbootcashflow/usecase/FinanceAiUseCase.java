package org.delcom.ifs25043springbootcashflow.usecase;

import org.delcom.ifs25043springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25043springbootcashflow.domain.entity.Transaction;
import org.delcom.ifs25043springbootcashflow.domain.entity.TransactionType;
import org.delcom.ifs25043springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25043springbootcashflow.domain.exception.ValidationException;
import org.delcom.ifs25043springbootcashflow.domain.repository.IFinanceAiService;
import org.delcom.ifs25043springbootcashflow.domain.repository.ITransactionRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Use case integrasi AI: meminta calon transaksi ke port AI lalu menyimpannya
 * lewat port repository. Tidak ada komponen Vaadin maupun kode HTTP di sini.
 */
public class FinanceAiUseCase {

    private final IFinanceAiService aiService;
    private final ITransactionRepository transactionRepository;

    public FinanceAiUseCase(IFinanceAiService aiService, ITransactionRepository transactionRepository) {
        this.aiService = aiService;
        this.transactionRepository = transactionRepository;
    }

    /** Meminta daftar calon transaksi dari AI berdasarkan instruksi pengguna. */
    public List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException {
        if (prompt == null || prompt.trim().isEmpty()) {
            throw new ValidationException("Prompt instruksi tidak boleh kosong");
        }
        return aiService.generateTransactions(prompt.trim());
    }

    /** Menyimpan hasil preview AI ke repository milik pengguna. */
    public List<Transaction> saveGeneratedTransactions(int userId, List<AiGeneratedTransaction> items)
            throws ValidationException {
        if (items == null || items.isEmpty()) {
            throw new ValidationException("Tidak ada transaksi hasil AI untuk disimpan");
        }
        List<Transaction> saved = new ArrayList<>();
        for (AiGeneratedTransaction item : items) {
            Transaction transaction = item.type() == TransactionType.INCOME
                    ? transactionRepository.saveIncome(userId, item.description(), item.amount(), null)
                    : transactionRepository.saveExpense(userId, item.description(), item.amount(), null);
            saved.add(transaction);
        }
        return saved;
    }
}
