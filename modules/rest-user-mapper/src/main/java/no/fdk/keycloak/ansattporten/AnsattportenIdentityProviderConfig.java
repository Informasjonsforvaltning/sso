package no.fdk.keycloak.ansattporten;

import com.fasterxml.jackson.databind.JsonNode;
import org.keycloak.broker.oidc.OIDCIdentityProviderConfig;
import org.keycloak.models.IdentityProviderModel;
import org.keycloak.models.RealmModel;
import org.keycloak.util.JsonSerialization;

import java.io.IOException;

public class AnsattportenIdentityProviderConfig extends OIDCIdentityProviderConfig {

    public static final String AUTHORIZATION_DETAILS = "authorizationDetails";

    public AnsattportenIdentityProviderConfig() {
        super();
    }

    public AnsattportenIdentityProviderConfig(IdentityProviderModel model) {
        super(model);
    }

    /**
     * @return the configured authorization_details as compact JSON, or null if none is configured.
     * @throws IllegalArgumentException if the configured value is not a valid authorization_details array.
     */
    public String getAuthorizationDetails() {
        String value = getConfig().get(AUTHORIZATION_DETAILS);
        if (value == null || value.isBlank()) {
            return null;
        }
        return parseAuthorizationDetails(value).toString();
    }

    @Override
    public void validate(RealmModel realm) {
        super.validate(realm);
        getAuthorizationDetails();
    }

    static JsonNode parseAuthorizationDetails(String value) {
        JsonNode node;
        try {
            node = JsonSerialization.mapper.readTree(value);
        } catch (IOException e) {
            throw new IllegalArgumentException("authorization_details is not valid JSON");
        }
        if (node == null || !node.isArray() || node.isEmpty()) {
            throw new IllegalArgumentException("authorization_details must be a non-empty JSON array");
        }
        for (JsonNode entry : node) {
            if (!entry.isObject() || !entry.path("type").isTextual()) {
                throw new IllegalArgumentException("every authorization_details entry must be an object with a 'type'");
            }
        }
        return node;
    }
}
