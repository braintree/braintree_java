package com.braintreegateway.unittest.graphql;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.braintreegateway.graphql.inputs.TokenizePayPalApprovalTokenInput;

class TokenizePayPalApprovalTokenInputTest {

    @Test
    @SuppressWarnings("unchecked")
    void testToGraphQLVariablesWithAllFields() {
        TokenizePayPalApprovalTokenInput input = TokenizePayPalApprovalTokenInput.builder()
            .approvalToken("BA-123456789")
            .paypalMerchantId("MERCHANT123")
            .clientMutationId("mutation-id-123")
            .build();

        assertEquals("BA-123456789", input.getApprovalToken());
        assertEquals("MERCHANT123", input.getPayPalMerchantId());
        assertEquals("mutation-id-123", input.getClientMutationId());

        Map<String, Object> variables = input.toGraphQLVariables();

        assertEquals("mutation-id-123", variables.get("clientMutationId"));
        assertTrue(variables.containsKey("paypalApprovalToken"));
        Map<String, Object> paypalApprovalToken = (Map<String, Object>) variables.get("paypalApprovalToken");
        assertEquals("BA-123456789", paypalApprovalToken.get("approvalToken"));
        assertEquals("MERCHANT123", paypalApprovalToken.get("paypalMerchantId"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testToGraphQLVariablesWithRequiredFieldsOnly() {
        TokenizePayPalApprovalTokenInput input = TokenizePayPalApprovalTokenInput.builder()
            .approvalToken("BA-123456789")
            .paypalMerchantId("MERCHANT123")
            .build();

        Map<String, Object> variables = input.toGraphQLVariables();

        assertFalse(variables.containsKey("clientMutationId"));
        assertTrue(variables.containsKey("paypalApprovalToken"));
        Map<String, Object> paypalApprovalToken = (Map<String, Object>) variables.get("paypalApprovalToken");
        assertEquals("BA-123456789", paypalApprovalToken.get("approvalToken"));
        assertEquals("MERCHANT123", paypalApprovalToken.get("paypalMerchantId"));
    }
}
