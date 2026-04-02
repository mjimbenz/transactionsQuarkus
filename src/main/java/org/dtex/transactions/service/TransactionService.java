package org.dtex.transactions.service;

import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.model.TransactionType;

import java.util.List;

public interface TransactionService {

    List<Transaction> getAll(TransactionType type);

    Transaction getById(String id);

    void deleteById(String id);       // Soft delete

    Transaction cancel(String id);

}
