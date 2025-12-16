package com.erp.exception;

import java.math.BigDecimal;

public class InsufficientStockException extends BusinessException {

    public InsufficientStockException(String productoCodigo, BigDecimal solicitado, BigDecimal disponible) {
        super(String.format(
                "Stock insuficiente para el producto %s. Solicitado: %s, Disponible: %s",
                productoCodigo,
                solicitado.toPlainString(),
                disponible.toPlainString()
        ));
    }
}
