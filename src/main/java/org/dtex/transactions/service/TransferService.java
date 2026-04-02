package org.dtex.transactions.service;

import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.model.TransferTransactionRequest;

public interface TransferService {
    Transaction createTransfer(org.dtex.transactions.model.TransferTransactionRequest request);
}
