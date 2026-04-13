package org.dtex.transactions.service.impl;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.domain.TransactionFactory;
import org.dtex.transactions.infrastructure.repository.TransactionRepository;
import org.dtex.transactions.model.TransferTransactionRequest;
import org.dtex.transactions.service.TransferService;

import org.dtex.transactions.service.messaging.TransactionProducerKafkaService;
import org.jboss.logging.Logger;

import java.util.Objects;

/**
 * Service implementation responsible for creating transfer transactions.
 * Performs validation and delegates creation to the TransactionFactory.
 */
@ApplicationScoped
public class TransferServiceImpl implements TransferService {

    private static final Logger LOG = Logger.getLogger(TransferServiceImpl.class);

    @Inject
    TransactionRepository repository;
    @Inject
    TransactionProducerKafkaService transactionProducerKafkaService;

    @Inject
    TransactionFactory factory;

    /**
     * Creates and persists a transfer transaction.
     *
     * @param request transfer data containing source, destination, amount and currency.
     * @return the created Transaction.
     */
    @Override
    public Transaction create(TransferTransactionRequest request) {

        LOG.info("Processing transfer transaction request...");

        validateRequest(request);

        Transaction transaction = factory.createTransfer(
                request.getSourceAccountId(),
                request.getDestinationAccountId(),
                request.getAmount(),
                request.getCurrency()
        );

        repository.save(transaction);
        transactionProducerKafkaService.sendTransaction(transaction);
        LOG.infof("Transfer transaction created successfully. transactionId=%s",
                transaction.getTransactionId());

        return transaction;
    }

    // -----------------------------
    // VALIDATION
    // -----------------------------

    private void validateRequest(TransferTransactionRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Transfer request cannot be null");
        }

        if (request.getSourceAccountId() == null || request.getSourceAccountId().isBlank()) {
            throw new IllegalArgumentException("Source account ID cannot be null or empty");
        }

        if (request.getDestinationAccountId() == null || request.getDestinationAccountId().isBlank()) {
            throw new IllegalArgumentException("Destination account ID cannot be null or empty");
        }

        if (request.getAmount() == null || request.getAmount() <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than 0");
        }

        if (request.getCurrency() == null || request.getCurrency().isBlank()) {
            throw new IllegalArgumentException("Currency cannot be null or empty");
        }
    }
}