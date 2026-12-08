package com.aqa.jhipster.contract.consumer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

/**
 * The part of a bank account that the stand-in downstream consumer actually reads.
 *
 * <p>The provider also returns {@code name}; this consumer does not use it, so it is
 * deliberately absent here and therefore absent from the pact. Unknown fields are
 * ignored: a consumer reads tolerantly, unlike the framework's strict generated DTOs.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AccountBalance(Long id, BigDecimal balance) {
}
