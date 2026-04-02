package org.dtex.transactions.service.impl;


import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.exception.DomainException;
import org.dtex.transactions.exception.NotFoundException;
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


        if (all == null) {
            throw new NotFoundException("Transaction not found: ");
        }


        return all.stream()
                .filter(t -> t.getTransactionType() == type)
                .collect(Collectors.toList());
    }

    @Override
    public Transaction getById(String id) {

        Transaction t = repository.findById(id);
        if (t == null) {
            throw new NotFoundException("Transaction not found: " + id);
        }

        return t;
    }

    @Override
    public void deleteById(String id) {
        Transaction t = repository.findById(id);
        if (t == null) {
            throw new NotFoundException("Transaction not found: " + id);
        }
        repository.delete(id);
    }

    @Override
    public Transaction cancel(String id) {
        Transaction t = repository.findById(id);

        if (t == null) {
            throw new NotFoundException("Transaction not found: " + id);
        }


        try {
            t.cancel();
            repository.update(t);
        } catch (IllegalStateException ex) {
            throw new DomainException(ex.getMessage());
        }


        return t;
    }
}

