package com.sqx.app.wallet.wallet.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WalletRechargeExtraTest {

    @Test
    void parse_shouldReturnEmptyWhenBlank() {
        WalletRechargeExtra extra = WalletRechargeExtra.parse(null);
        assertNull(extra.getOrderNo());
        assertNull(extra.getPayChannel());
    }

    @Test
    void parse_shouldReadJsonFields() {
        WalletRechargeExtra extra = WalletRechargeExtra.parse(
                "{\"orderNo\":\"R001\",\"payChannel\":\"wx\",\"payAppId\":\"app1\",\"refunded\":true}");

        assertEquals("R001", extra.getOrderNo());
        assertEquals("wx", extra.getPayChannel());
        assertEquals("app1", extra.getPayAppId());
        assertTrue(extra.getRefunded());
    }

    @Test
    void parse_shouldIgnoreMalformedJson() {
        WalletRechargeExtra extra = WalletRechargeExtra.parse("{bad-json");
        assertNull(extra.getOrderNo());
    }

    @Test
    void toJson_shouldSkipBlankFields() {
        WalletRechargeExtra extra = new WalletRechargeExtra();
        extra.setOrderNo("R002");
        extra.setPayChannel("ali");
        extra.setRefunded(false);

        String json = extra.toJson();

        assertTrue(json.contains("R002"));
        assertTrue(json.contains("ali"));
        assertFalse(json.contains("refunded"));
    }

    @Test
    void settersAndGetters_shouldRoundTrip() {
        WalletRechargeExtra extra = new WalletRechargeExtra();
        extra.setBusinessType("wallet_recharge");
        extra.setPayTradeNo("T001");

        assertEquals("wallet_recharge", extra.getBusinessType());
        assertEquals("T001", extra.getPayTradeNo());
    }
}
