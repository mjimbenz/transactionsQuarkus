package org.dtex.transactions.service.impl;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.domain.TransactionFactory;
import org.dtex.transactions.infrastructure.repository.TransactionRepository;
import org.dtex.transactions.model.TransferTransactionRequest;
import org.dtex.transactions.service.TransferService;

import java.util.Objects;

@ApplicationScoped
public class TransferServiceImpl implements TransferService {

    @Inject
    TransactionRepository repository;

    @Inject
    TransactionFactory factory;

    @Override
    public Transaction createTransfer(TransferTransactionRequest request) {

        Objects.requireNonNull(request, "Request cannot be null");

        Transaction transaction = factory.createTransfer(
                request.getSourceAccountId(),
                request.getDestinationAccountId(),
                request.getAmount(),
                request.getCurrency()
        );

        repository.save(transaction);
        return transaction;
    }

}
