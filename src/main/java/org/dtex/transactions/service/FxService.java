package org.dtex.transactions.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.model.FxTransactionRequest;

/**
 * Domain service responsible for handling foreign exchange (FX) operations.
 *
 * <p>This service abstracts the application-level rules required to
 * execute FX transactions, delegating domain rules to the {@link org.dtex.transactions.domain.Transaction}
 * aggregate and infrastructure concerns to the repository and external adapters.</p>
 *
 * <p>Implementations must ensure:</p>
 * <ul>
 *     <li>Request validation</li>
 *     <li>Correct selection and application of exchange rates</li>
 *     <li>Transaction creation through the {@code TransactionFactory}</li>
 *     <li>Publishing domain events (if required)</li>
 * </ul>
 */
public interface FxService {

    /**
     * Creates an FX transaction based on the provided request data.
     *
     * @param request the FX request information (validated)
     * @return the created {@link Transaction}
     */
    Transaction create(@Valid @NotNull FxTransactionRequest request);
}