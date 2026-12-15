package no.fdk.keycloak.ansattporten;

import jakarta.ws.rs.core.UriBuilder;
import org.keycloak.broker.oidc.KeycloakOIDCIdentityProviderFactory;
import org.keycloak.broker.oidc.OIDCIdentityProvider;
import org.keycloak.broker.oidc.OIDCIdentityProviderFactory;
import org.keycloak.broker.provider.AuthenticationRequest;
import org.keycloak.broker.provider.IdentityProviderMapper;
import org.keycloak.models.KeycloakSession;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * OpenID Connect provider that adds a configured {@code authorization_details} to the authorization request.
 *
 * <p>Ansattporten only offers representation when the request carries {@code authorization_details}. Keycloak has no
 * default for it, and our clients do not send one. A value the client sent and the provider forwards takes precedence.
 */
public class AnsattportenIdentityProvider extends OIDCIdentityProvider {

    static final String AUTHORIZATION_DETAILS_PARAM = "authorization_details";

    private static final List<String> OIDC_PROVIDER_IDS = List.of(
            OIDCIdentityProviderFactory.PROVIDER_ID,
            KeycloakOIDCIdentityProviderFactory.PROVIDER_ID
    );

    private final AnsattportenIdentityProviderConfig ansattportenConfig;

    public AnsattportenIdentityProvider(KeycloakSession session, AnsattportenIdentityProviderConfig config) {
        super(session, config);
        this.ansattportenConfig = config;
    }

    @Override
    protected UriBuilder createAuthorizationUrl(AuthenticationRequest request) {
        UriBuilder uriBuilder = super.createAuthorizationUrl(request);
        String authorizationDetails = ansattportenConfig.getAuthorizationDetails();
        if (authorizationDetails == null) {
            return uriBuilder;
        }
        String query = uriBuilder.build().getRawQuery();
        if (hasParameter(query, AUTHORIZATION_DETAILS_PARAM)) {
            return uriBuilder;
        }
        // Appended pre-encoded, as Keycloak does for forwarded parameters: the JSON braces would otherwise be read as
        // URI template variables.
        String parameter = AUTHORIZATION_DETAILS_PARAM + "=" + URLEncoder.encode(authorizationDetails, StandardCharsets.UTF_8);
        uriBuilder.replaceQuery(query == null || query.isEmpty() ? parameter : query + "&" + parameter);
        return uriBuilder;
    }

    @Override
    public boolean isMapperSupported(IdentityProviderMapper mapper) {
        return super.isMapperSupported(mapper)
                || Arrays.stream(mapper.getCompatibleProviders()).anyMatch(OIDC_PROVIDER_IDS::contains);
    }

    static boolean hasParameter(String rawQuery, String name) {
        if (rawQuery == null || rawQuery.isEmpty()) {
            return false;
        }
        return Arrays.stream(rawQuery.split("&"))
                .map(pair -> pair.split("=", 2)[0])
                .anyMatch(name::equals);
    }
}
