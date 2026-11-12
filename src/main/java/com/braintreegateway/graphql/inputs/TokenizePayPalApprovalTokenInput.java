package com.braintreegateway.graphql.inputs;

import java.util.HashMap;
import java.util.Map;

import com.braintreegateway.Request;
import com.braintreegateway.util.Experimental;

/**
 * Input for tokenizing a PayPal approval token via GraphQL.
 */
@Experimental("This class is experimental and may change in future releases.")
public class TokenizePayPalApprovalTokenInput extends Request {
    private final String approvalToken;
    private final String clientMutationId;
    private final String paypalMerchantId;

    private TokenizePayPalApprovalTokenInput(Builder builder) {
        this.approvalToken = builder.approvalToken;
        this.clientMutationId = builder.clientMutationId;
        this.paypalMerchantId = builder.paypalMerchantId;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String getApprovalToken() {
        return approvalToken;
    }

    public String getClientMutationId() {
        return clientMutationId;
    }

    public String getPayPalMerchantId() {
        return paypalMerchantId;
    }

    @Override
    public Map<String, Object> toGraphQLVariables() {
        Map<String, Object> paypalApprovalToken = new HashMap<>();
        if (approvalToken != null) {
            paypalApprovalToken.put("approvalToken", approvalToken);
        }
        if (paypalMerchantId != null) {
            paypalApprovalToken.put("paypalMerchantId", paypalMerchantId);
        }

        Map<String, Object> variables = new HashMap<>();
        variables.put("paypalApprovalToken", paypalApprovalToken);
        if (clientMutationId != null) {
            variables.put("clientMutationId", clientMutationId);
        }

        return variables;
    }

    public static class Builder {
        private String approvalToken;
        private String clientMutationId;
        private String paypalMerchantId;

        public Builder approvalToken(String approvalToken) {
            this.approvalToken = approvalToken;
            return this;
        }

        public TokenizePayPalApprovalTokenInput build() {
            return new TokenizePayPalApprovalTokenInput(this);
        }

        public Builder clientMutationId(String clientMutationId) {
            this.clientMutationId = clientMutationId;
            return this;
        }

        public Builder paypalMerchantId(String paypalMerchantId) {
            this.paypalMerchantId = paypalMerchantId;
            return this;
        }
    }
}
