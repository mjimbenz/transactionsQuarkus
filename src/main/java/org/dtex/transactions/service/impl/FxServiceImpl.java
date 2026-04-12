package org.dtex.transactions.service.impl;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.dtex.transactions.domain.Transaction;
import org.dtex.transactions.domain.TransactionFactory;
import org.dtex.transactions.exception.BadRequestException;
import org.dtex.transactions.exception.DomainException;
import org.dtex.transactions.infrastructure.exchangerate.ExchangeRateAdapter;
import org.dtex.transactions.infrastructure.exchangerate.dto.ExchangeRateResponse;
import org.dtex.transactions.infrastructure.kafka.mapper.AvroMapper;
//import org.dtex.transactions.infrastructure.kafka.TransactionCanceledProducer;
//import org.dtex.transactions.infrastructure.kafka.TransactionProducer;
import org.dtex.transactions.infrastructure.repository.TransactionRepository;
import org.dtex.transactions.service.FxService;

import org.dtex.transactions.model.FxTransactionRequest;
import org.dtex.transactions.model.FxOperationType;
import org.dtex.transactions.service.impl.dto.AppliedRateResponse;

import org.dtex.transactions.service.messaging.TransactionProducerKafkaService;
import org.jboss.logging.Logger;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Implementation of FX operations service.
 * Handles validation, exchange rate retrieval, transaction creation and publication.
 */
@ApplicationScoped
public class FxServiceImpl implements FxService {

    private static final Logger LOG = Logger.getLogger(FxServiceImpl.class);

    @Inject TransactionRepository repository;
    @Inject ExchangeRateAdapter exchangeRatePort;
    @Inject TransactionFactory factory;
    @Inject
    TransactionProducerKafkaService transactionProducerKafkaService;
//    @Inject TransactionProducer producer;
//    @Inject TransactionCanceledProducer producerC;
    @Inject AvroMapper eMaper;

    @Override
    public Transaction create(FxTransactionRequest request) {

        LOG.info("Processing FX operation request...");

        validateRequestNotNull(request);
        validateOperation(request.getOperation());
        validateAmount(request.getSourceAmount());

        ExchangeRateResponse rate = fetchExchangeRate();
        AppliedRateResponse appliedRate = determineAppliedRate(request, rate);

        Transaction result = persistFxTransaction(request, appliedRate);

        LOG.infof("FX Operation successfully created. transactionId=%s",
                result.getTransactionId());

        return result;
    }

    // -----------------------------
    // VALIDATION
    // -----------------------------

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

    // -----------------------------
    // EXCHANGE RATE
    // -----------------------------

    private ExchangeRateResponse fetchExchangeRate() {
        LOG.debug("Fetching today's exchange rate...");

        ExchangeRateResponse rate = exchangeRatePort.getTodayRate();

        if (rate == null) {
            LOG.error("Failed to obtain exchange rate");
            throw new DomainException("Unable to fetch exchange rate");
        }

        return rate;
    }

    private AppliedRateResponse determineAppliedRate(
            FxTransactionRequest req,
            ExchangeRateResponse rate
    ) {
        LOG.debugf("Determining applied rate for operation=%s", req.getOperation());

        OffsetDateTime effectiveDateTime =
                rate.fecha() != null
                        ? LocalDate.parse(rate.fecha().toString())
                        .atStartOfDay()
                        .atOffset(ZoneOffset.of("-05:00"))
                        : null;

        return switch (req.getOperation()) {

            case BUY -> {
                Double venta = rate.venta().doubleValue();
                if (venta == null || venta <= 0) {
                    throw new DomainException("Invalid 'venta' exchange rate");
                }
                yield AppliedRateResponse.builder()
                        .amount(req.getSourceAmount() / venta)
                        .rateApplied(venta)
                        .effectiveDate(effectiveDateTime)
                        .build();
            }

            case SELL -> {
                Double compra = rate.compra().doubleValue();
                if (compra == null || compra <= 0) {
                    throw new DomainException("Invalid 'compra' exchange rate");
                }
                yield AppliedRateResponse.builder()
                        .amount(req.getSourceAmount() * compra)
                        .rateApplied(compra)
                        .effectiveDate(effectiveDateTime)
                        .build();
            }
        };
    }

    // -----------------------------
    // PERSIST & PUBLISH
    // -----------------------------

    private Transaction persistFxTransaction(FxTransactionRequest request, AppliedRateResponse appliedRate) {

        LOG.info("Creating FX transaction entity...");

        Transaction t = factory.createFx(
                request.getSourceAccountId(),
                request.getOperation(),

                request.getSourceCurrency(),
                request.getTargetCurrency(),
                appliedRate.amount(),
                appliedRate.rateApplied(),
                appliedRate.effectiveDate()
        );

        LOG.infof("Publishing event for transactionId=%s", t.getTransactionId());
        transactionProducerKafkaService.sendTransaction(t);
//        producer.publish(t);
        repository.save(t);

        return t;
    }
}