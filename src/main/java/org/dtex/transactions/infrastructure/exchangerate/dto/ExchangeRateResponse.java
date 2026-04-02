package org.dtex.transactions.infrastructure.exchangerate.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExchangeRateResponse(
        LocalDate fecha,
        BigDecimal compra,
        BigDecimal venta,
        BigDecimal sunat
) {
}
