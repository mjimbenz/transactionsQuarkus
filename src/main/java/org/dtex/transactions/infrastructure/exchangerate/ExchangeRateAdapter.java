package org.dtex.transactions.infrastructure.exchangerate;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.dtex.transactions.infrastructure.exchangerate.dto.ExchangeRateResponse;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

/**
 * Infrastructure adapter that provides access to the external exchange rate provider.
 *
 * <p>This class acts as the implementation of the exchange rate port used by the
 * application layer, delegating all external HTTP REST communication to the
 * {@link ExchangeRateClient}.</p>
 *
 * <p>Design notes:</p>
 * <ul>
 *     <li>Part of the Infrastructure layer (Hexagonal Architecture).</li>
 *     <li>Application layer should depend on an abstract port, not this class directly.</li>
 *     <li>Use this adapter for logging, resiliency, transformations or normalization.</li>
 * </ul>
 */
@ApplicationScoped
public class ExchangeRateAdapter {

    private static final Logger LOG = Logger.getLogger(ExchangeRateAdapter.class);

    @Inject
    @RestClient
    ExchangeRateClient client;

    /**
     * Retrieves today's exchange rate from the external provider.
     *
     * @return the exchange rate response with buy/sell/reference rates.
     * @throws RuntimeException if the external service is unreachable or returns invalid data.
     */
    public ExchangeRateResponse getTodayRate() {
        try {
            LOG.debug("Requesting today's exchange rate from external provider...");
            var response = client.getTodayRate();

            LOG.infof("Exchange rate retrieved: compra=%s, venta=%s, fecha=%s",
                    response.compra(), response.venta(), response.fecha());

            return response;

        } catch (Exception ex) {
            LOG.error("Failed to retrieve exchange rate from external provider", ex);
            throw new RuntimeException("Exchange Rate provider error: " + ex.getMessage(), ex);
        }
    }
}