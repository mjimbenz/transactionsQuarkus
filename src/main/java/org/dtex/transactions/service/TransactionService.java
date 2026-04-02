package org.dtex.transactions.service;

import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.model.TransactionType;

import java.util.Date;
import java.util.List;

public interface TransactionService {

    List<Transaction> getAll(String sourceAccountId, TransactionType type, String currency, Date createdAt);

    Transaction getById(String id);

    void deleteById(String id);       // Soft delete

    Transaction cancel(String id);

}
