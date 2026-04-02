package org.dtex.transactions.service.impl;


import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.domain.TransactionFactory;
import org.dtex.transactions.infrastructure.repository.TransactionRepository;
import org.dtex.transactions.service.FxService;
import org.dtex.transactions.model.FxTransactionRequest;

import java.util.Objects;

@ApplicationScoped
public class FxServiceImpl implements FxService {

    @Inject
    TransactionRepository repository;

    @Inject
    TransactionFactory factory;

    @Override
    public Transaction createFxOperation(FxTransactionRequest request) {

        Objects.requireNonNull(request, "Request cannot be null");

        org.dtex.transactions.model.FxOperationType op = request.getOperation();

        Transaction t = factory.createFx(
                request.getSourceAccountId(),
                op,
                request.getSourceCurrency(),
                request.getTargetCurrency(),
                request.getSourceAmount()
        );

        repository.save(t);
        return t;
    }
}
