package org.dtex.transactions.service;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.Valid;
import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.model.TransferTransactionRequest;

/**
 * Application service responsible for handling money transfer operations.
 *
 * <p>This service coordinates the creation of transfer transactions,
 * delegating domain rules to the {@link org.dtex.transactions.domain.Transaction}
 * aggregate and relying on the infrastructure layer for persistence.</p>
 *
 * <p>Implementations must ensure:</p>
 * <ul>
 *     <li>Input validation</li>
 *     <li>Correct instantiation of the transaction through the TransactionFactory</li>
 *     <li>Persistence through the TransactionRepository</li>
 *     <li>Emission of events (optional, depending on architecture)</li>
 * </ul>
 */
public interface TransferService {

    /**
     * Creates a transfer transaction based on the provided request.
     *
     * @param request the transfer details including source account, destination account,
     *                amount, and currency (validated via Bean Validation).
     * @return the created {@link Transaction}
     */
    Transaction create(@Valid @NotNull TransferTransactionRequest request);
}
