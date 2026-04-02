package org.dtex.transactions.service.impl;


import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.infrastructure.repository.TransactionRepository;
import org.dtex.transactions.service.TransactionService;

import java.util.List;
import java.util.stream.Collectors;

import org.dtex.transactions.model.TransactionType;

@ApplicationScoped
public class TransactionServiceImpl implements TransactionService {

    @Inject
    TransactionRepository repository;

    @Override
    public List<Transaction> getAll(TransactionType type) {
        List<Transaction> all = repository.findAll();

        if (type == null) {
            return all;
        }

        return all.stream()
                .filter(t -> t.getTransactionType() == type)
                .collect(Collectors.toList());
    }

    @Override
    public Transaction getById(String id) {
        return repository.findById(id);
    }

    @Override
    public void deleteById(String id) {
        repository.delete(id);
    }

    @Override
    public Transaction cancel(String id) {
        Transaction t = repository.findById(id);

        if (t == null) {
            return null;
        }

        t.cancel();
        repository.update(t);
        return t;
    }
}

