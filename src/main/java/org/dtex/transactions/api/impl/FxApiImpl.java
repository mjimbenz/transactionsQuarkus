package org.dtex.transactions.api.impl;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.dtex.transactions.api.FxApi;
import org.dtex.transactions.api.mapper.TransactionDtoMapper;
import org.dtex.transactions.model.FxTransactionRequest;
import org.dtex.transactions.service.FxService;

import org.jboss.logging.Logger;

/**
 * REST endpoint implementation for FX Transactions.
 *
 * <p>This API layer handles HTTP concerns only and delegates business
 * responsibilities to the {@link FxService}. Mapping between DTOs and
 * domain objects is performed through {@link TransactionDtoMapper} to
 * ensure a clean separation between layers.</p>
 */
@RequestScoped
@Path("/transactions/fx")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class FxApiImpl implements FxApi {

    private static final Logger LOG = Logger.getLogger(FxApiImpl.class);

    @Inject
    FxService service;

    /**
     * Creates a new FX transaction.
     *
     * @param request validated FX transaction request
     * @return HTTP 201 with transaction DTO
     */
    @POST
    @Override
    public Response createFxTransaction(FxTransactionRequest request) {
        LOG.info("Received FX transaction request");

        var domain = service.create(request);

        LOG.infof("FX transaction created successfully. id=%s",
                domain.getTransactionId());

        var dto = TransactionDtoMapper.toDto(domain);

        return Response
                .status(Response.Status.CREATED)
                .entity(dto)
                .build();
    }
}