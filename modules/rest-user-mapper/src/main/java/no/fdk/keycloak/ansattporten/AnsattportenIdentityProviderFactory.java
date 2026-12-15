package no.fdk.keycloak.ansattporten;

import org.keycloak.broker.oidc.OIDCIdentityProviderFactory;
import org.keycloak.models.IdentityProviderModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.provider.ProviderConfigProperty;
import org.keycloak.provider.ProviderConfigurationBuilder;

import java.util.List;

/**
 * The id must contain "oidc": the admin console shows the full OpenID Connect settings only for such providers.
 */
public class AnsattportenIdentityProviderFactory extends OIDCIdentityProviderFactory {

    public static final String PROVIDER_ID = "ansattporten-oidc";

    @Override
    public String getId() {
        return PROVIDER_ID;
    }

    @Override
    public String getName() {
        return "Ansattporten (OpenID Connect)";
    }

    @Override
    public AnsattportenIdentityProvider create(KeycloakSession session, IdentityProviderModel model) {
        return new AnsattportenIdentityProvider(session, new AnsattportenIdentityProviderConfig(model));
    }

    @Override
    public AnsattportenIdentityProviderConfig createConfig() {
        return new AnsattportenIdentityProviderConfig();
    }

    @Override
    public List<ProviderConfigProperty> getConfigProperties() {
        return ProviderConfigurationBuilder.create()
                .property()
                .name(AnsattportenIdentityProviderConfig.AUTHORIZATION_DETAILS)
                .label("Authorization details")
                .helpText("JSON array sent as authorization_details on every authorization request, unless the "
                        + "client's own value is forwarded. Leave empty to send none.")
                .type(ProviderConfigProperty.TEXT_TYPE)
                .add()
                .build();
    }
}
