package com.braintreegateway.unittest;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;

import com.braintreegateway.Configuration;
import com.braintreegateway.Environment;
import com.braintreegateway.PayPalAccountGateway;
import com.braintreegateway.PayPalAccountRequest;
import com.braintreegateway.Result;
import com.braintreegateway.ValidationErrorCode;
import com.braintreegateway.exceptions.AuthorizationException;
import com.braintreegateway.exceptions.NotFoundException;
import com.braintreegateway.exceptions.ServerException;
import com.braintreegateway.graphql.inputs.TokenizePayPalApprovalTokenInput;
import com.braintreegateway.graphql.types.TokenizePayPalApprovalTokenPayload;
import com.braintreegateway.testhelpers.TestHelper;
import com.braintreegateway.util.GraphQLClient;
import com.braintreegateway.util.Http;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class PayPalAccountGatewayTest {
    private Http http;
    private Configuration configuration;
    private GraphQLClient graphQLClient;
    private PayPalAccountGateway gateway;

    @BeforeEach
    public void createGateway() {
        http = mock(Http.class);
        graphQLClient = mock(GraphQLClient.class);
        configuration = new Configuration(
                Environment.DEVELOPMENT, "integration_merchant_id", "public_key", "private_key");
        gateway = new PayPalAccountGateway(http, configuration, graphQLClient);
    }

    @Test
    public void findThrowsNotFoundForTraversalToken() {
        assertThrows(NotFoundException.class, () -> gateway.find("../../foo"));
    }

    @Test
    public void deleteThrowsNotFoundForTraversalToken() {
        assertThrows(NotFoundException.class, () -> gateway.delete("../../foo"));
    }

    @Test
    public void updateThrowsNotFoundForTraversalToken() {
        assertThrows(NotFoundException.class, () -> gateway.update("../../foo", new PayPalAccountRequest()));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void tokenizeApprovalTokenInvokesGraphQLClient() throws IOException {
        Map<String, Object> successResponse = TestHelper.readResponseFromJsonResource(
            "unittest/paypal_approval_token/tokenize_successful_response.json");
        ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
        when(graphQLClient.query(anyString(), any(Map.class))).thenReturn(successResponse);

        TokenizePayPalApprovalTokenInput input = TokenizePayPalApprovalTokenInput.builder()
            .approvalToken("BA-123456789")
            .paypalMerchantId("MERCHANT123")
            .clientMutationId("mutation-id-123")
            .build();

        gateway.tokenizeApprovalToken(input);

        verify(graphQLClient, times(1)).query(
            argThat(query ->
                query.contains("mutation TokenizePayPalApprovalToken") &&
                query.contains("tokenizePayPalApprovalToken(input: $input)")
            ),
            captor.capture()
        );
        Map<String, Object> variables = captor.getValue();
        assertTrue(variables.containsKey("input"));
        assertEquals(input.toGraphQLVariables(), variables.get("input"));
    }

    @Test
    public void tokenizeApprovalTokenOnSuccess() throws IOException {
        Map<String, Object> successResponse = TestHelper.readResponseFromJsonResource(
            "unittest/paypal_approval_token/tokenize_successful_response.json");
        when(graphQLClient.query(anyString(), any(Map.class))).thenReturn(successResponse);

        TokenizePayPalApprovalTokenInput input = TokenizePayPalApprovalTokenInput.builder()
            .approvalToken("BA-123456789")
            .paypalMerchantId("MERCHANT123")
            .build();

        Result<TokenizePayPalApprovalTokenPayload> result = gateway.tokenizeApprovalToken(input);

        assertTrue(result.isSuccess());
        assertEquals("mutation-id-123", result.getTarget().getClientMutationId());
        assertEquals("tokenppat_abc123", result.getTarget().getId());
        assertEquals("legacy-abc123", result.getTarget().getNonce());
        assertEquals("legacy-abc123", result.getTarget().getLegacyId());
        assertEquals("SINGLE_USE", result.getTarget().getUsage());
        assertEquals("2026-10-20T18:00:00.000000Z", result.getTarget().getCreatedAt());
    }

    @Test
    public void tokenizeApprovalTokenOnValidationErrors() throws IOException {
        Map<String, Object> errorResponse = TestHelper.readResponseFromJsonResource(
            "unittest/paypal_approval_token/validation_error_response.json");
        when(graphQLClient.query(anyString(), any(Map.class))).thenReturn(errorResponse);

        TokenizePayPalApprovalTokenInput input = TokenizePayPalApprovalTokenInput.builder()
            .approvalToken("")
            .paypalMerchantId("MERCHANT123")
            .build();

        Result<TokenizePayPalApprovalTokenPayload> result = gateway.tokenizeApprovalToken(input);

        assertFalse(result.isSuccess());
        assertEquals(1, result.getErrors().getAllValidationErrors().size());
        assertEquals(
            ValidationErrorCode.PAYPAL_APPROVAL_TOKEN_REQUIRED,
            result.getErrors().getAllValidationErrors().get(0).getCode()
        );
    }

    @Test
    public void tokenizeApprovalTokenThrowsServerExceptionOnMalformedResponse() {
        when(graphQLClient.query(anyString(), any(Map.class))).thenReturn(new HashMap<>());

        TokenizePayPalApprovalTokenInput input = TokenizePayPalApprovalTokenInput.builder()
            .approvalToken("BA-123456789")
            .paypalMerchantId("MERCHANT123")
            .build();

        assertThrows(ServerException.class, () -> gateway.tokenizeApprovalToken(input));
    }

    @Test
    public void tokenizeApprovalTokenPropagatesGraphQLClientExceptions() {
        when(graphQLClient.query(anyString(), any(Map.class)))
            .thenThrow(new AuthorizationException("The requested field is not accessible"));

        TokenizePayPalApprovalTokenInput input = TokenizePayPalApprovalTokenInput.builder()
            .approvalToken("BA-123456789")
            .paypalMerchantId("MERCHANT123")
            .build();

        assertThrows(AuthorizationException.class, () -> gateway.tokenizeApprovalToken(input));
    }
}
