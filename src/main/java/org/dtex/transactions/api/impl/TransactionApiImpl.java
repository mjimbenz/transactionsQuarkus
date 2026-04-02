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

@RequestScoped
@Path("/transactions")
public class TransactionApiImpl implements TransactionApi {

    @Inject
    TransactionService service;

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

    @Override
    public Response getTransactionById(String transactionId) {

        var domain = service.getById(transactionId);

        if (domain == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(TransactionDtoMapper.toDto(domain)).build();
    }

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
