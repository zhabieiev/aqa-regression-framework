package com.aqa.jhipster.contract.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;

import static java.net.HttpURLConnection.HTTP_OK;
import static java.net.HttpURLConnection.HTTP_UNAUTHORIZED;
import static java.util.Objects.requireNonNull;

/**
 * Stand-in for a downstream "bank-account-reader" service's HTTP client.
 *
 * <p>This is the consumer under test in the Pact example. It deliberately does not use the
 * regression-core transport: it represents another team's code, with its own HTTP client,
 * its own minimal model, and its own handling of an unauthenticated response.
 */
public class BankAccountReaderClient {

    private static final String BANK_ACCOUNT_PATH = "/api/bank-accounts/%d";
    private static final String AUTHORIZATION = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    private final URI baseUri;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public BankAccountReaderClient(final URI baseUri) {
        this.baseUri = requireNonNull(baseUri, "Base URI is required");
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public AccountBalance getAccountBalance(final long id, final String accessToken) {
        return get(id, Optional.of(requireNonNull(accessToken, "Access token is required")));
    }

    public AccountBalance getAccountBalanceWithoutToken(final long id) {
        return get(id, Optional.empty());
    }

    private AccountBalance get(final long id, final Optional<String> accessToken) {
        final HttpRequest.Builder builder = HttpRequest.newBuilder(baseUri.resolve(BANK_ACCOUNT_PATH.formatted(id)))
                .header("Accept", "application/json")
                .GET();
        accessToken.ifPresent(token -> builder.header(AUTHORIZATION, BEARER_PREFIX + token));

        final HttpResponse<String> response = send(builder.build());
        return switch (response.statusCode()) {
            case HTTP_OK -> read(response.body());
            case HTTP_UNAUTHORIZED -> throw new UnauthorizedException(
                    "Bank account %d was not returned: the provider requires authentication".formatted(id));
            default -> throw new IllegalStateException(
                    "Unexpected status %d for bank account %d".formatted(response.statusCode(), id));
        };
    }

    private HttpResponse<String> send(final HttpRequest request) {
        try {
            return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        } catch (final InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while requesting a bank account", e);
        }
    }

    private AccountBalance read(final String body) {
        try {
            return objectMapper.readValue(body, AccountBalance.class);
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
