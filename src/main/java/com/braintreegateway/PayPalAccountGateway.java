package com.braintreegateway;

import java.util.HashMap;
import java.util.Map;

import com.braintreegateway.exceptions.NotFoundException;
import com.braintreegateway.exceptions.ServerException;
import com.braintreegateway.graphql.inputs.TokenizePayPalApprovalTokenInput;
import com.braintreegateway.graphql.types.TokenizePayPalApprovalTokenPayload;
import com.braintreegateway.util.GraphQLClient;
import com.braintreegateway.util.Http;
import com.braintreegateway.util.StringUtils;
import com.braintreegateway.util.NodeWrapper;

public class PayPalAccountGateway {
    private static final String TOKENIZE_PAYPAL_APPROVAL_TOKEN_MUTATION =
        "mutation TokenizePayPalApprovalToken($input: TokenizePayPalApprovalTokenInput!) { " +
        "  tokenizePayPalApprovalToken(input: $input) { " +
        "    clientMutationId " +
        "    paymentMethod { " +
        "      createdAt " +
        "      id " +
        "      legacyId " +
        "      usage " +
        "    } " +
        "  } " +
        "}";

    private Configuration configuration;
    private GraphQLClient graphQLClient;
    private Http http;

    public PayPalAccountGateway(Http http, Configuration configuration) {
        this(http, configuration, new GraphQLClient(configuration));
    }

    public PayPalAccountGateway(Http http, Configuration configuration, GraphQLClient graphQLClient) {
        this.http = http;
        this.configuration = configuration;
        this.graphQLClient = graphQLClient;
    }

    public PayPalAccount find(String token) {
        if (StringUtils.isInvalidPathSegment(token)) {
            throw new NotFoundException();
        }

        return new PayPalAccount(http.get(configuration.getMerchantPath() + "/payment_methods/paypal_account/" + token));
    }

    public Result<PayPalAccount> delete(String token) {
        if (StringUtils.isInvalidPathSegment(token)) {
            throw new NotFoundException();
        }

        http.delete(configuration.getMerchantPath() + "/payment_methods/paypal_account/" + token);
        return new Result<PayPalAccount>();
    }

    public Result<PayPalAccount> update(String token, PayPalAccountRequest request) {
        if (StringUtils.isInvalidPathSegment(token)) {
            throw new NotFoundException();
        }

        NodeWrapper response = http.put(configuration.getMerchantPath() + "/payment_methods/paypal_account/" + token, request);
        return new Result<PayPalAccount>(response, PayPalAccount.class);
    }

    /**
     * Tokenizes a PayPal approval token and returns a payload containing a single-use payment method.
     *
     * @param input The input parameters for tokenizing the PayPal approval token.
     * @return a {@link Result} object with {@link TokenizePayPalApprovalTokenPayload} if successful, or validation errors otherwise.
     * @throws ServerException If there is an unexpected error parsing the response.
     */
    public Result<TokenizePayPalApprovalTokenPayload> tokenizeApprovalToken(TokenizePayPalApprovalTokenInput input) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("input", input.toGraphQLVariables());

        Map<String, Object> response = graphQLClient.query(TOKENIZE_PAYPAL_APPROVAL_TOKEN_MUTATION, variables);
        ValidationErrors errors = GraphQLClient.getErrors(response);
        if (errors != null) {
            return new Result<>(errors);
        }

        try {
            Map<String, Object> payloadData = getValue(response, "data.tokenizePayPalApprovalToken");
            TokenizePayPalApprovalTokenPayload payload = new TokenizePayPalApprovalTokenPayload(payloadData);
            return new Result<>(payload);
        } catch (ClassCastException e) {
            throw new ServerException("Couldn't parse response: " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T getValue(Map<String, Object> response, String key) {
        Map<String, Object> map = response;
        String[] keyParts = key.split("\\.");
        for (int k = 0; k < keyParts.length - 1; k++) {
            String subKey = keyParts[k];
            map = popValue(map, subKey);
        }
        String lastKey = keyParts[keyParts.length - 1];
        return popValue(map, lastKey);
    }

    @SuppressWarnings("unchecked")
    private static <T> T popValue(Map<String, Object> response, String key) {
        if (response == null || !response.containsKey(key)) {
            throw new ServerException("Couldn't parse response");
        }
        return (T) response.get(key);
    }
}
