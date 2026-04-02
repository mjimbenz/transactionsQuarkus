package org.dtex.transactions.domain;
import org.dtex.transactions.model.FxOperationType;

public class TransactionFactory {


    public Transaction createTransfer(
            String sourceAccountId,
            String destinationAccountId,
            Double amount,
            String currency) {

        return Transaction.createTransfer(
                sourceAccountId,
                destinationAccountId,
                amount,
                currency
        );
    }

    public Transaction createFx(
            String sourceAccountId,
            FxOperationType operation,
            String sourceCurrency,
            String targetCurrency,
            Double amount) {

        return Transaction.createFx(
                sourceAccountId,
                operation,
                sourceCurrency,
                targetCurrency,
                amount
        );
    }

}
