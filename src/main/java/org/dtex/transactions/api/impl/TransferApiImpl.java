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

import org.dtex.transactions.api.TransferApi;
import org.dtex.transactions.api.mapper.TransactionDtoMapper;
import org.dtex.transactions.model.TransferTransactionRequest;
import org.dtex.transactions.service.TransferService;

import org.jboss.logging.Logger;

/**
 * REST endpoint implementation for Transfer Transactions.
 *
 * <p>This layer handles HTTP and request/response mapping responsibilities.
 * Business rules are delegated to {@link TransferService}, and DTO/domain
 * transformations are handled by {@link TransactionDtoMapper} to maintain
 * a clean separation between layers.</p>
 */
@RequestScoped
@Path("/transactions/transfers")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class TransferApiImpl implements TransferApi {

    private static final Logger LOG = Logger.getLogger(TransferApiImpl.class);

    @Inject
    TransferService service;

    /**
     * Creates a new transfer transaction.
     *
     * @param request validated transfer request
     * @return HTTP 201 with result DTO
     */
    @POST
    @Override
    public Response createTransferTransaction(TransferTransactionRequest request) {

        LOG.info("Received transfer transaction request");

        var domain = service.create(request);

        LOG.infof("Transfer transaction created successfully. id=%s",
                domain.getTransactionId());

        var dto = TransactionDtoMapper.toDto(domain);

        return Response.status(Response.Status.CREATED)
                .entity(dto)
                .build();
    }
}