package org.dtex.transactions.service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.model.TransactionType;

import java.util.Date;
import java.util.List;

/**
 * Application service responsible for managing {@link Transaction} aggregates.
 * <p>
 * This service exposes high-level use cases involving retrieval, cancellation
 * and soft deletion of transactions, delegating persistence to the
 * {@link org.dtex.transactions.infrastructure.repository.TransactionRepository}
 * and enforcing domain rules present inside the {@link Transaction} aggregate.
 * </p>
 */
public interface TransactionService {

    /**
     * Retrieves a filtered list of transactions matching the provided criteria.
     *
     * @param sourceAccountId filter by originating account (optional)
     * @param type            filter by transaction type (optional)
     * @param currency        filter by currency (optional)
     * @param createdAt       filter by creation date (optional)
     * @return a list of matching transactions
     */
    List<Transaction> getAll(String sourceAccountId,
                             TransactionType type,
                             String currency,
                             Date createdAt);

    /**
     * Retrieves a transaction by its unique identifier.
     *
     * @param id the transaction ID
     * @return the transaction instance
     * @throws org.dtex.transactions.exception.NotFoundException if no transaction exists with the given ID
     */
    Transaction getById(@NotBlank String id);

    /**
     * Soft deletes a transaction by marking it as deleted or inactive.
     *
     * @param id the transaction ID
     * @throws org.dtex.transactions.exception.NotFoundException if no transaction exists with the given ID
     */
    void deleteById(@NotBlank String id);

    /**
     * Cancels an existing transaction, triggering domain rules within the aggregate.
     *
     * @param id the transaction ID
     * @return the updated transaction
     * @throws org.dtex.transactions.exception.NotFoundException if no transaction exists with the given ID
     * @throws org.dtex.transactions.exception.DomainException   if cancellation is not allowed
     */
    Transaction cancel(@NotBlank String id);

}