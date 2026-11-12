package com.braintreegateway;

import com.braintreegateway.util.NodeWrapper;
import java.util.Calendar;

public class AchMandate {

    private String text;
    private Calendar acceptedAt;

    public AchMandate(NodeWrapper node) {
        text = node.findString("text");
        acceptedAt = node.findDate("accepted-at");
    }

    // TODO: Review removing in NEXT_MAJOR_VERSION
    public String getText() {
        return text;
    }

    public Calendar getAcceptedAt() {
        return acceptedAt;
    }
}
