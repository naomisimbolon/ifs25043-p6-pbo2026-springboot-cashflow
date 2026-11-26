package org.delcom.ifs25043springbootcashflow.domain.repository;

import org.delcom.ifs25043springbootcashflow.domain.entity.AiGeneratedTransaction;
import org.delcom.ifs25043springbootcashflow.domain.exception.DomainException;

import java.util.List;

/**
 * Port AI di layer domain. Implementasinya bisa berupa HTTP OpenAI-compatible
 * maupun stub in-memory untuk pengujian; use case tidak bergantung pada keduanya.
 */
public interface IFinanceAiService {
    /** Menghasilkan calon transaksi dari instruksi pengguna. */
    List<AiGeneratedTransaction> generateTransactions(String prompt) throws DomainException;
}
