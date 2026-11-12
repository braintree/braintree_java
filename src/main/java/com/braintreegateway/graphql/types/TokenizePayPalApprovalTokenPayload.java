package com.braintreegateway.graphql.types;

import java.util.Map;

import com.braintreegateway.exceptions.ServerException;
import com.braintreegateway.util.Experimental;

/**
 * Represents the payload returned from tokenizing a PayPal approval token.
 */
@Experimental("This class is experimental and may change in future releases.")
public class TokenizePayPalApprovalTokenPayload {
    private final String clientMutationId;
    private final String createdAt;
    private final String id;
    private final String legacyId;
    private final String usage;

    public TokenizePayPalApprovalTokenPayload(Map<String, Object> payloadMap) {
        if (payloadMap == null) {
            throw new ServerException("Couldn't parse response");
        }

        this.clientMutationId = getValueOptional(payloadMap, "clientMutationId");
        Map<String, Object> paymentMethod = popValue(payloadMap, "paymentMethod");
        this.createdAt = getValueOptional(paymentMethod, "createdAt");
        this.id = popValue(paymentMethod, "id");
        this.legacyId = popValue(paymentMethod, "legacyId");
        this.usage = getValueOptional(paymentMethod, "usage");
    }

    public String getClientMutationId() {
        return clientMutationId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getId() {
        return id;
    }

    public String getLegacyId() {
        return legacyId;
    }

    public String getNonce() {
        return legacyId;
    }

    public String getUsage() {
        return usage;
    }

    @SuppressWarnings("unchecked")
    private static <T> T getValueOptional(Map<String, Object> map, String key) {
        if (!map.containsKey(key)) {
            return null;
        }
        return (T) map.get(key);
    }

    @SuppressWarnings("unchecked")
    private static <T> T popValue(Map<String, Object> map, String key) {
        if (!map.containsKey(key) || map.get(key) == null) {
            throw new ServerException("Couldn't parse response");
        }
        return (T) map.get(key);
    }
}
