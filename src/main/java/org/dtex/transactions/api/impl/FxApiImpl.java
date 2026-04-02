package org.dtex.transactions.api.impl;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import org.dtex.transactions.api.FxApi;
import org.dtex.transactions.model.FxTransactionRequest;

@RequestScoped
@Path("/transactions/fx")
public class FxApiImpl implements FxApi {
    @Override
    public Response createFxTransaction(FxTransactionRequest fxTransactionRequest) {
        return Response.status(Response.Status.NOT_IMPLEMENTED).build();
    }
}
