package org.dtex.transactions.service.impl;


import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.domain.TransactionFactory;
import org.dtex.transactions.exception.BadRequestException;
import org.dtex.transactions.exception.DomainException;
import org.dtex.transactions.infrastructure.exchangerate.ExchangeRateAdapter;
import org.dtex.transactions.infrastructure.exchangerate.dto.ExchangeRateResponse;
import org.dtex.transactions.infrastructure.repository.TransactionRepository;
import org.dtex.transactions.service.FxService;
import org.dtex.transactions.model.FxTransactionRequest;
import org.dtex.transactions.model.FxOperationType;

import java.math.BigDecimal;
import java.util.Objects;

@ApplicationScoped
public class FxServiceImpl implements FxService {

    @Inject
    TransactionRepository repository;

    @Inject
    ExchangeRateAdapter exchangeRatePort;

    @Inject
    TransactionFactory factory;

    @Override
    public Transaction createFxOperation(FxTransactionRequest request) {


        validateRequestNotNull(request);
        validateOperation(request.getOperation());
        validateAmount(request.getSourceAmount());

        var rate = fetchExchangeRate();
        double appliedRate = determineAppliedRate(request.getOperation(),request.getSourceAmount(), rate);
        return persistFxTransaction(request, appliedRate);

    }


    private void validateRequestNotNull(FxTransactionRequest request) {
        if (request == null) {
            throw new BadRequestException("FX request cannot be null");
        }
    }


    private void validateOperation(FxOperationType op) {
        if (op == null) {
            throw new BadRequestException("FX operation must be BUY or SELL");
        }
    }


    private void validateAmount(Double amount) {
        if (amount == null || amount <= 0) {
            throw new BadRequestException("Source amount must be greater than 0");
        }
    }


    private ExchangeRateResponse fetchExchangeRate() {
        var rate = exchangeRatePort.getTodayRate();
        if (rate == null) {
            throw new DomainException("Unable to fetch exchange rate");
        }
        return rate;
    }


    private double determineAppliedRate(
            FxOperationType op,
            double sourceAmount,
            ExchangeRateResponse rate
    ) {
        return switch (op) {
            case BUY -> {
                if (rate.venta() == null || rate.venta().doubleValue() <= 0) {
                    throw new DomainException("Invalid 'venta' exchange rate");
                }
                yield sourceAmount / rate.venta().doubleValue();
            }
            case SELL -> {
                if (rate.compra() == null || rate.compra().doubleValue() <= 0) {
                    throw new DomainException("Invalid 'compra' exchange rate");
                }
                yield sourceAmount * rate.compra().doubleValue();
            }
        };
    }


    private Transaction persistFxTransaction(FxTransactionRequest request, double targetAmount) {

        Transaction t = factory.createFx(
                request.getSourceAccountId(),
                request.getOperation(),
                request.getSourceCurrency(),
                request.getTargetCurrency(),
                targetAmount
        );


        repository.save(t);
        return t;
    }

}
