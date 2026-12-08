package com.aqa.jhipster.contract.consumer;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.math.BigDecimal;
import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Consumer side of the Pact example: records what "bank-account-reader" needs from the
 * JHipster backend. Runs against the Pact mock server only; no application or credentials.
 */
@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "jhipster-sample-app", pactVersion = PactSpecVersion.V4)
class BankAccountReaderPactTest {

    private static final String CONSUMER = "bank-account-reader";
    private static final String ACCOUNT_EXISTS = "a bank account exists";
    private static final String AUTHORIZATION = "Authorization";
    private static final String EXAMPLE_TOKEN = "example-token";

    @Pact(consumer = CONSUMER)
    V4Pact existingBankAccount(final PactDslWithProvider builder) {
        return builder.given(ACCOUNT_EXISTS)
                .uponReceiving("a request for an existing bank account")
                .method("GET")
                .pathFromProviderState("/api/bank-accounts/${id}", "/api/bank-accounts/1")
                .matchHeader(AUTHORIZATION, "^Bearer .+$", "Bearer " + EXAMPLE_TOKEN)
                .willRespondWith()
                .status(200)
                .matchHeader("Content-Type", "application/json(;.*)?", "application/json")
                .body(new PactDslJsonBody()
                        .integerType("id", 1L)
                        .numberType("balance", new BigDecimal("100.50")))
                .toPact(V4Pact.class);
    }

    @Pact(consumer = CONSUMER)
    V4Pact requestWithoutToken(final PactDslWithProvider builder) {
        return builder.uponReceiving("a request for a bank account without a token")
                .method("GET")
                .path("/api/bank-accounts/1")
                .willRespondWith()
                .status(401)
                .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "existingBankAccount")
    void readsTheBalanceOfAnExistingBankAccount(final MockServer mockServer) {
        final BankAccountReaderClient client = new BankAccountReaderClient(URI.create(mockServer.getUrl()));

        final AccountBalance account = client.getAccountBalance(1L, EXAMPLE_TOKEN);

        assertThat(account.id()).isEqualTo(1L);
        assertThat(account.balance()).isNotNull();
    }

    @Test
    @PactTestFor(pactMethod = "requestWithoutToken")
    void reportsAnUnauthenticatedRequestAsUnauthorized(final MockServer mockServer) {
        final BankAccountReaderClient client = new BankAccountReaderClient(URI.create(mockServer.getUrl()));

        assertThatThrownBy(() -> client.getAccountBalanceWithoutToken(1L))
                .isInstanceOf(UnauthorizedException.class);
    }
}
