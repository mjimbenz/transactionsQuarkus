package org.dtex.transactions.domain;
import io.swagger.annotations.Scope;
import jakarta.enterprise.context.ApplicationScoped;
import org.dtex.transactions.model.FxOperationType;

import java.time.OffsetDateTime;

@ApplicationScoped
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
            Double sourceAmount,
            Double exchangeRateUsed,
            OffsetDateTime effectiveDate
    ) {
        return Transaction.createFx(
                sourceAccountId,
                operation,
                sourceCurrency,
                targetCurrency,
                sourceAmount,
                exchangeRateUsed,
                effectiveDate
        );

    }

}
