package org.dtex.transactions.api.impl;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import org.dtex.transactions.api.TransferApi;
import org.dtex.transactions.api.mapper.TransactionDtoMapper;
import org.dtex.transactions.model.TransferTransactionRequest;
import org.dtex.transactions.service.TransferService;

@RequestScoped
@Path("/transactions/transfers")
public class TransferApiImpl implements TransferApi {

    @Inject
    TransferService service;

    @Override
    public Response createTransferTransaction(TransferTransactionRequest request) {
        var domain = service.createTransfer(request);
        var dto = TransactionDtoMapper.toDto(domain);
        return Response.status(Response.Status.CREATED).entity(dto).build();
    }

}
