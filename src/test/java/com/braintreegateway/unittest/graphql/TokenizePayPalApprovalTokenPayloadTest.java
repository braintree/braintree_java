package com.braintreegateway.unittest.graphql;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import com.braintreegateway.exceptions.ServerException;
import com.braintreegateway.graphql.types.TokenizePayPalApprovalTokenPayload;
import com.braintreegateway.testhelpers.TestHelper;

public class TokenizePayPalApprovalTokenPayloadTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testPayloadFromDataMap() throws IOException {
        Map<String, Object> successResponse = TestHelper.readResponseFromJsonResource(
            "unittest/paypal_approval_token/tokenize_successful_response.json");
        Map<String, Object> data = (Map<String, Object>) successResponse.get("data");

        TokenizePayPalApprovalTokenPayload payload = new TokenizePayPalApprovalTokenPayload(
            (Map<String, Object>) data.get("tokenizePayPalApprovalToken"));

        assertEquals("mutation-id-123", payload.getClientMutationId());
        assertEquals("tokenppat_abc123", payload.getId());
        assertEquals("legacy-abc123", payload.getNonce());
        assertEquals("legacy-abc123", payload.getLegacyId());
        assertEquals("SINGLE_USE", payload.getUsage());
        assertEquals("2026-10-20T18:00:00.000000Z", payload.getCreatedAt());
    }

    @Test
    public void testPayloadThrowsServerExceptionWhenPaymentMethodMissing() {
        Map<String, Object> invalidMap = new HashMap<>();
        invalidMap.put("clientMutationId", "mutation-id-123");

        assertThrows(ServerException.class, () -> new TokenizePayPalApprovalTokenPayload(invalidMap));
    }

    @Test
    public void testPayloadThrowsServerExceptionWhenLegacyIdMissing() {
        Map<String, Object> paymentMethod = new HashMap<>();
        paymentMethod.put("id", "tokenppat_abc123");

        Map<String, Object> invalidMap = new HashMap<>();
        invalidMap.put("paymentMethod", paymentMethod);

        assertThrows(ServerException.class, () -> new TokenizePayPalApprovalTokenPayload(invalidMap));
    }
}
