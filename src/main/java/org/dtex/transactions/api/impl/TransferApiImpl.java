package org.dtex.transactions.api.impl;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import org.dtex.transactions.api.TransferApi;
import org.dtex.transactions.model.TransferTransactionRequest;

@RequestScoped
@Path("/transactions/transfers")
public class TransferApiImpl implements TransferApi {
    @Override
    public Response createTransferTransaction(TransferTransactionRequest transferTransactionRequest) {
        return Response.status(Response.Status.NOT_IMPLEMENTED).build();
    }
}
