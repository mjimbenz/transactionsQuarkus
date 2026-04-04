package org.dtex.transactions.api.impl;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import org.dtex.transactions.api.TransactionApi;
import org.dtex.transactions.api.mapper.TransactionDtoMapper;
import org.dtex.transactions.model.TransactionType;
import org.dtex.transactions.service.TransactionService;

import java.util.Date;
import java.util.stream.Collectors;
/**
 * REST endpoint implementation for general transaction operations.
 *
 * <p>This API layer exposes read and write operations for transactions,
 * delegating business logic to {@link TransactionService}. It handles
 * input validation, HTTP formatting, and mapping domain objects to DTOs
 * using {@link TransactionDtoMapper}.</p>
 */
@RequestScoped
@Path("/transactions")
public class TransactionApiImpl implements TransactionApi {

    @Inject
    TransactionService service;


    // ------------------------------------------------------
    // GET FILTERED TRANSACTIONS
    // ------------------------------------------------------
    @Override
    public Response getTransactions(
            String sourceAccountId,
            TransactionType transactionType,
            String currency,
            Date createdAt) {


        var list = service.getAll(sourceAccountId, transactionType, currency, createdAt)
                .stream()
                .map(TransactionDtoMapper::toDto)
                .toList();

        return Response.ok(list).build();

    }


    // ------------------------------------------------------
    // GET TRANSACTION BY ID
    // ------------------------------------------------------
    @Override
    public Response getTransactionById(String transactionId) {

        var domain = service.getById(transactionId);

        if (domain == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(TransactionDtoMapper.toDto(domain)).build();
    }



    // ------------------------------------------------------
    // SOFT DELETE TRANSACTION
    // ------------------------------------------------------

    @Override
    public Response deleteTransaction(String transactionId) {

        var domain = service.getById(transactionId);
        if (domain == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        // Soft delete
        service.deleteById(transactionId);

        return Response.noContent().build();
    }


    // ------------------------------------------------------
    // CANCEL TRANSACTION
    // ------------------------------------------------------

    @Override
    public Response cancelTransaction(String transactionId) {

        var domain = service.cancel(transactionId);

        if (domain == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        var dto = TransactionDtoMapper.toDto(domain);

        return Response.ok(dto).build();
    }

}
