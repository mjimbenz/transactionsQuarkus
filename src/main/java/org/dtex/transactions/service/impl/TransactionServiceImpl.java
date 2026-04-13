package org.dtex.transactions.service.impl;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import jakarta.transaction.Transactional;
import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.exception.DomainException;
import org.dtex.transactions.exception.NotFoundException;
import org.dtex.transactions.infrastructure.repository.TransactionRepository;
import org.dtex.transactions.model.TransactionType;
import org.dtex.transactions.service.TransactionService;

import org.dtex.transactions.service.messaging.TransactionCProducerKafkaService;
import org.jboss.logging.Logger;

import java.util.Date;
import java.util.List;

/**
 * Service implementation providing CRUD operations for domain transactions.
 */
@ApplicationScoped
public class TransactionServiceImpl implements TransactionService {

    private static final Logger LOG = Logger.getLogger(TransactionServiceImpl.class);

    @Inject
    TransactionRepository repository;

    @Inject
    TransactionCProducerKafkaService producerKafkaService;

    /**
     * Returns a filtered list of transactions based on optional parameters.
     */
    @Override
    public List<Transaction> getAll(
            String sourceAccountId,
            TransactionType type,
            String currency,
            Date createdAt
    ) {
        LOG.debug("Fetching filtered transactions...");
        return repository.findFiltered(sourceAccountId, type, currency, createdAt);
    }

    /**
     * Retrieves a transaction by ID or throws {@link NotFoundException} if not found.
     */
    @Override
    public Transaction getById(String id) {
        LOG.debugf("Fetching transaction with id=%s", id);

        Transaction t = repository.findById(id);
        if (t == null) {
            LOG.warnf("Transaction not found: %s", id);
            throw new NotFoundException("Transaction not found: " + id);
        }

        return t;
    }

    /**
     * Deletes a transaction by ID, raising an exception if it doesn't exist.
     */
    @Override
    @Transactional
    public void deleteById(String id) {
        LOG.infof("Deleting transaction id=%s", id);

        Transaction t = repository.findById(id);
        if (t == null) {
            LOG.warnf("Attempt to delete non-existing transaction: %s", id);
            throw new NotFoundException("Transaction not found: " + id);
        }
        producerKafkaService.sendTransaction(t);
        LOG.infof("Transaction deleted successfully. id=%s", id);
    }

    /**
     * Cancels an existing transaction, validating its state.
     */
    @Override
    @Transactional
    public Transaction cancel(String id) {
        LOG.infof("Canceling transaction id=%s", id);

        Transaction t = repository.findById(id);

        if (t == null) {
            LOG.warnf("Attempt to cancel non-existing transaction: %s", id);
            throw new NotFoundException("Transaction not found: " + id);
        }

        try {
            t.cancel();
            repository.update(t);
            LOG.infof("Transaction canceled successfully. id=%s", id);

        } catch (IllegalStateException ex) {
            LOG.errorf(ex, "Error canceling transaction id=%s", id);
            throw new DomainException(ex.getMessage());
        }

        return t;
    }
}