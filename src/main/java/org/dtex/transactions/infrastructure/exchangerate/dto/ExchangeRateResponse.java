package org.dtex.transactions.infrastructure.exchangerate.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO representing the official exchange rate information obtained from
 * the external exchange rate provider (e.g., SUNAT or other institutions).
 *
 * <p>This record is immutable and used strictly as a data carrier at the
 * infrastructure boundary layer, keeping domain logic isolated from
 * external API contracts.</p>
 *
 * @param fecha   the date when the exchange rate was published or made effective
 * @param compra  the buy rate (how much the institution buys foreign currency)
 * @param venta   the sell rate (how much the institution sells foreign currency)
 * @param sunat   the average or reference rate published by SUNAT, if available
 */
public record ExchangeRateResponse(

        @NotNull(message = "fecha (exchange rate date) cannot be null")
        LocalDate fecha,

        @NotNull(message = "'compra' rate cannot be null")
        @Positive(message = "'compra' rate must be greater than 0")
        BigDecimal compra,

        @NotNull(message = "'venta' rate cannot be null")
        @Positive(message = "'venta' rate must be greater than 0")
        BigDecimal venta,

        // Puede ser null si la API no provee un tipo SUNAT
        BigDecimal sunat
) {
}