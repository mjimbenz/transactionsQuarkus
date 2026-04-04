package org.dtex.transactions.infrastructure.exchangerate;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;

import org.dtex.transactions.infrastructure.exchangerate.dto.ExchangeRateResponse;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * REST client responsible for retrieving exchange rate information
 * from the external FX provider.
 *
 * <p>This interface is implemented automatically by the
 * MicroProfile REST Client and configured using the key
 * {@code exchange-rate-api} in your application properties.</p>
 *
 * <p>Typical usage involves injecting this interface into infrastructure
 * adapters or application services to fetch the daily FX rate used during
 * FX transaction processing.</p>
 *
 * <p><strong>Design note:</strong> This client should be considered part of the
 * infra layer of a hexagonal/clean architecture. Application and domain layers
 * must not depend directly on it; instead, they should depend on an abstract
 * port such as {@code ExchangeRateAdapter}.</p>
 */
@Path("/tipo-cambio")
@RegisterRestClient(configKey = "exchange-rate-api")
public interface ExchangeRateClient {

    /**
     * Retrieves the official exchange rate for the current day from the provider.
     *
     * @return the exchange rate response containing buy, sell, and reference rates
     */
    @GET
    @Path("/today.json")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    ExchangeRateResponse getTodayRate();
}