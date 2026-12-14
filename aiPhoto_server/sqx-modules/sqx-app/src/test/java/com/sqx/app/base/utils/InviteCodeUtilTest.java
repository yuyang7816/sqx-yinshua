package com.sqx.app.base.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class InviteCodeUtilTest {

    @Test
    void normalize_shouldReturnNullWhenBlank() {
        assertNull(InviteCodeUtil.normalize(null));
        assertNull(InviteCodeUtil.normalize(""));
        assertNull(InviteCodeUtil.normalize("   "));
    }

    @Test
    void normalize_shouldStripPrefixAndUpperCase() {
        assertEquals("HUIPVG", InviteCodeUtil.normalize("邀请码：huipvg"));
        assertEquals("ABC123", InviteCodeUtil.normalize("inviteCode: abc123"));
        assertEquals("XYZ9", InviteCodeUtil.normalize("invitationCode： xyz9 "));
    }

    @Test
    void normalize_shouldExtractValidCodeFromMixedText() {
        assertEquals("HUIPVG", InviteCodeUtil.normalize("我的邀请码 HUIPVG 欢迎注册"));
    }

    @Test
    void resolve_shouldPreferPrimaryValue() {
        assertEquals("PRIMARY", InviteCodeUtil.resolve("primary", "fallback"));
        assertEquals("FALLBACK", InviteCodeUtil.resolve(null, "fallback"));
        assertNull(InviteCodeUtil.resolve(null, null));
    }
}
