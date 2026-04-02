package org.dtex.transactions.infrastructure.exchangerate;


import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.dtex.transactions.infrastructure.exchangerate.dto.ExchangeRateResponse;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@Path("/tipo-cambio")
@RegisterRestClient(configKey = "exchange-rate-api")
public interface ExchangeRateClient {

    @GET
    @Path("/today.json")
    @Produces(MediaType.APPLICATION_JSON)
    ExchangeRateResponse getTodayRate();
}

