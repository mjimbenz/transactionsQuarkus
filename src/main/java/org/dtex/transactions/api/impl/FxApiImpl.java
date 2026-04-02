package org.dtex.transactions.api.impl;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import org.dtex.transactions.api.FxApi;
import org.dtex.transactions.api.mapper.TransactionDtoMapper;
import org.dtex.transactions.model.FxTransactionRequest;
import org.dtex.transactions.service.FxService;

@RequestScoped
@Path("/transactions/fx")
public class FxApiImpl implements FxApi {

    @Inject
    FxService service;

    @Override
    public Response createFxTransaction(FxTransactionRequest request) {
        var domain = service.createFxOperation(request);
        var dto = TransactionDtoMapper.toDto(domain);
        return Response.status(Response.Status.CREATED).entity(dto).build();
    }

}
