package com.sqx.app.base.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 邀请码工具
 */
public final class InviteCodeUtil {

    private static final Pattern INVITE_CODE_PATTERN = Pattern.compile("[A-Z0-9]{4,32}", Pattern.CASE_INSENSITIVE);

    private InviteCodeUtil() {
    }

    public static String normalize(String value) {
        if (StringUtils.isBlank(value)) {
            return null;
        }
        String code = StringUtils.trim(value)
                .replaceAll("(?i)^邀请码[:：]\\s*", "")
                .replaceAll("(?i)^inviteCode[:：]\\s*", "")
                .replaceAll("(?i)^invitationCode[:：]\\s*", "")
                .replaceAll("\\s+", "");
        Matcher matcher = INVITE_CODE_PATTERN.matcher(code);
        if (matcher.find()) {
            return StringUtils.upperCase(matcher.group());
        }
        return StringUtils.upperCase(code);
    }

    public static String resolve(String primary, String fallback) {
        return StringUtils.defaultIfBlank(normalize(primary), normalize(fallback));
    }
}
