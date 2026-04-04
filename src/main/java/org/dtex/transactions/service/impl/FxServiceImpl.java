package org.dtex.transactions.service.impl;


import com.dtex.transactions.events.TransactionCanceledEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.domain.TransactionFactory;
import org.dtex.transactions.exception.BadRequestException;
import org.dtex.transactions.exception.DomainException;
import org.dtex.transactions.infrastructure.exchangerate.ExchangeRateAdapter;
import org.dtex.transactions.infrastructure.exchangerate.dto.ExchangeRateResponse;
import org.dtex.transactions.infrastructure.kafka.AvroMapper;
import org.dtex.transactions.infrastructure.kafka.TransactionCanceledProducer;
import org.dtex.transactions.infrastructure.kafka.TransactionProducer;
import org.dtex.transactions.infrastructure.repository.TransactionRepository;
import org.dtex.transactions.service.FxService;
import org.dtex.transactions.model.FxTransactionRequest;
import org.dtex.transactions.model.FxOperationType;
import org.dtex.transactions.service.impl.dto.AppliedRateRespose;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@ApplicationScoped
public class FxServiceImpl implements FxService {

    @Inject
    TransactionRepository repository;

    @Inject
    ExchangeRateAdapter exchangeRatePort;

    @Inject
    TransactionFactory factory;


    @Inject
    TransactionProducer producer;
    @Inject
    TransactionCanceledProducer producerC;

    @Inject
    AvroMapper eMaper;


    @Override
    public Transaction createFxOperation(FxTransactionRequest request) {


        validateRequestNotNull(request);
        validateOperation(request.getOperation());
        validateAmount(request.getSourceAmount());

        var rate = fetchExchangeRate();
        AppliedRateRespose appliedRate = determineAppliedRate(request, rate);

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


    private AppliedRateRespose determineAppliedRate(
            FxTransactionRequest req,
            ExchangeRateResponse rate
    ) {

        OffsetDateTime effectiveDateTime =
                rate.fecha() != null
                        ? LocalDate.parse(rate.fecha().toString()).atStartOfDay().atOffset(ZoneOffset.of("-05:00"))
                        : null;

        return switch (req.getOperation()) {
            case BUY -> {
                if (rate.venta() == null || rate.venta().doubleValue() <= 0) {
                    throw new DomainException("Invalid 'venta' exchange rate");
                }
                yield AppliedRateRespose.builder()
                        .amount(req.getSourceAmount() / rate.venta().doubleValue())
                        .rateApplied(rate.venta().doubleValue())
                        .effectiveDate(effectiveDateTime)
                        .build();
            }
            case SELL -> {
                if (rate.compra() == null || rate.compra().doubleValue() <= 0) {
                    throw new DomainException("Invalid 'compra' exchange rate");
                }
                yield AppliedRateRespose.builder()
                        .amount(req.getSourceAmount() * rate.venta().doubleValue())
                        .rateApplied(rate.venta().doubleValue())
                        .effectiveDate(effectiveDateTime)
                        .build();
            }
        };
    }


    private Transaction persistFxTransaction(FxTransactionRequest request, AppliedRateRespose appliedRateRespose) {

        Transaction t = factory.createFx(
                request.getSourceAccountId(),
                request.getOperation(),
                request.getSourceCurrency(),
                request.getTargetCurrency(),
                appliedRateRespose.amount(),
                appliedRateRespose.rateApplied(),
                appliedRateRespose.effectiveDate()
        );

        producer.publish(t);

        for (int i = 1; i <= 1000; i++) {
            producerC.send();
        }

        repository.save(t);
        return t;
    }

}
