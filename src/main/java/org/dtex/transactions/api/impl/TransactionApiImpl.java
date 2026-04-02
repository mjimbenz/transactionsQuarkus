package org.dtex.transactions.api.impl;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import org.dtex.transactions.api.TransactionApi;
import org.dtex.transactions.model.TransactionType;

@RequestScoped
@Path("/transactions")
public class TransactionApiImpl implements TransactionApi {
    @Override
    public Response cancelTransaction(String transactionId) {
        return Response.status(Response.Status.NOT_IMPLEMENTED).build();
    }

    @Override
    public Response deleteTransaction(String transactionId) {
        return Response.status(Response.Status.NOT_IMPLEMENTED).build();
    }

    @Override
    public Response getTransactionById(String transactionId) {
        return Response.status(Response.Status.NOT_IMPLEMENTED).build();
    }

    @Override
    public Response getTransactions(TransactionType transactionType) {
        return Response.status(Response.Status.NOT_IMPLEMENTED).build();
    }
}
