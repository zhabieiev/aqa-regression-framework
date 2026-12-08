package com.aqa.jhipster.contract.provider;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.StateChangeAction;
import au.com.dius.pact.provider.junitsupport.loader.PactFolder;
import com.aqa.jhipster.api.models.generated.BankAccount;
import com.aqa.jhipster.api.services.AuthService;
import com.aqa.jhipster.api.services.BankAccountService;
import com.aqa.jhipster.api.steps.BankAccountSteps;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.core5.http.HttpRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;

import java.math.BigDecimal;
import java.net.MalformedURLException;
import java.net.URI;
import java.util.Map;

import static com.aqa.core.enumerations.Property.URL_API;
import static jakarta.ws.rs.core.HttpHeaders.AUTHORIZATION;

/**
 * Provider side of the Pact example: replays the published pact against the running
 * JHipster application. Requires the application at {@code url.api}.
 *
 * <p>The pact carries only an example bearer value. A real administrator token replaces it
 * per request, and only where the interaction sends an Authorization header, so the
 * unauthenticated interaction stays unauthenticated. The token value is never logged.
 */
@Slf4j
@Provider("jhipster-sample-app")
@PactFolder("pacts")
class JhipsterBankAccountProviderPactTest {

    private static final String CONTRACT_ACCOUNT_NAME = "pact-contract-bank-account";
    private static final String ACCOUNT_EXISTS = "a bank account exists";

    private final AuthService authService = new AuthService();
    private final BankAccountSteps bankAccountSteps = new BankAccountSteps(new BankAccountService(), authService);

    private Long createdAccountId;

    @BeforeEach
    void setTarget(final PactVerificationContext context) throws MalformedURLException {
        context.setTarget(HttpTestTarget.fromUrl(URI.create(URL_API.read()).toURL()));
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void verifyInteraction(final PactVerificationContext context, final HttpRequest request) {
        if (request.containsHeader(AUTHORIZATION)) {
            request.setHeader(AUTHORIZATION, authService.getAdminHeaders().get(AUTHORIZATION));
            log.info("Authorization header replaced with an administrator token for interaction '{}'",
                    context.getInteraction().getDescription());
        }
        context.verifyInteraction();
    }

    @State(value = ACCOUNT_EXISTS, action = StateChangeAction.SETUP)
    Map<String, Object> bankAccountExists() {
        final BankAccount body = new BankAccount();
        body.setName(CONTRACT_ACCOUNT_NAME);
        body.setBalance(new BigDecimal("100.50"));
        createdAccountId = bankAccountSteps.deleteAndCreate(body).getId();
        return Map.of("id", createdAccountId);
    }

    @State(value = ACCOUNT_EXISTS, action = StateChangeAction.TEARDOWN)
    void removeBankAccount() {
        if (createdAccountId != null) {
            bankAccountSteps.delete(createdAccountId);
            createdAccountId = null;
        }
    }
}
