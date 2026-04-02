package org.dtex.transactions.infrastructure.exchangerate;


import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.dtex.transactions.infrastructure.exchangerate.dto.ExchangeRateResponse;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@ApplicationScoped
public class ExchangeRateAdapter {

    @Inject
    @RestClient
    ExchangeRateClient client;

    public ExchangeRateResponse getTodayRate() {
        return client.getTodayRate();
    }
}

