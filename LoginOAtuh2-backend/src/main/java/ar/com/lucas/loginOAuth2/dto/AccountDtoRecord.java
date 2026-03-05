package ar.com.lucas.loginOAuth2.dto;

import java.math.BigDecimal;

public record AccountDtoRecord(
        Long id,
        String holderName,
        BigDecimal balance
) {}
