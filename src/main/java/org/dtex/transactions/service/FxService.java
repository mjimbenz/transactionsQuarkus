package org.dtex.transactions.service;

import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.model.FxTransactionRequest;

public interface FxService {
    Transaction createFxOperation(FxTransactionRequest request);
}
