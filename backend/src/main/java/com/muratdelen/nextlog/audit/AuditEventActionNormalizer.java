package com.muratdelen.nextlog.audit;

import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Set;

@Component
public class AuditEventActionNormalizer {

    private static final Set<String> STANDARD_ACTIONS = Set.of(
            "LOGIN_SUCCESS", "LOGIN_FAILED", "LOGOUT", "PASSWORD_RESET", "MFA_REQUIRED",
            "MFA_SUCCESS", "MFA_FAILED", "USER_CREATED", "USER_UPDATED",
            "USER_DISABLED", "USER_ENABLED", "USER_DELETED", "ROLE_ASSIGNED", "ROLE_REMOVED",
            "GROUP_ASSIGNED", "GROUP_REMOVED", "ADMIN_ACTION", "CLIENT_ACTION", "CLIENT_CREATED", "CLIENT_UPDATED",
            "PASSWORD_CHANGED", "MFA_ENABLED", "MFA_DISABLED", "SECURITY_ALERT", "SYSTEM_EVENT"
    );

    public String normalize(String rawAction, String status) {
        if (rawAction == null || rawAction.isBlank()) {
            return AuditEventAction.SYSTEM_EVENT.name();
        }

        String action = rawAction.trim().toUpperCase(Locale.ROOT);
        if (STANDARD_ACTIONS.contains(action)) {
            return action;
        }

        if ("LOGIN".equals(action)) {
            return isFailed(status) ? AuditEventAction.LOGIN_FAILED.name() : AuditEventAction.LOGIN_SUCCESS.name();
        }
        if ("LOGIN_ERROR".equals(action) || "CLIENT_LOGIN_ERROR".equals(action)) {
            return AuditEventAction.LOGIN_FAILED.name();
        }
        if ("LOGOUT".equals(action) || "LOGOUT_ERROR".equals(action)) {
            return AuditEventAction.LOGOUT.name();
        }
        if ("UPDATE_PASSWORD".equals(action) || "UPDATE_PASSWORD_ERROR".equals(action)) {
            return AuditEventAction.PASSWORD_RESET.name();
        }
        if ("REGISTER".equals(action) || "REGISTER_ERROR".equals(action)) {
            return AuditEventAction.USER_CREATED.name();
        }
        if ("UPDATE_PROFILE".equals(action) || "UPDATE_PROFILE_ERROR".equals(action)
                || "UPDATE_EMAIL".equals(action) || "UPDATE_EMAIL_ERROR".equals(action)
                || "VERIFY_EMAIL".equals(action) || "VERIFY_EMAIL_ERROR".equals(action)) {
            return AuditEventAction.USER_UPDATED.name();
        }
        if ("UPDATE_TOTP".equals(action) || "CONFIGURE_TOTP".equals(action)) {
            return AuditEventAction.MFA_SUCCESS.name();
        }
        if ("REMOVE_TOTP".equals(action)) {
            return AuditEventAction.MFA_DISABLED.name();
        }
        if (action.contains("MFA") && action.contains("ERROR")) return AuditEventAction.MFA_FAILED.name();
        if (action.contains("MFA") && action.contains("REQUIRED")) return AuditEventAction.MFA_REQUIRED.name();
        if (action.contains("CREATE") && action.contains("CLIENT")) return AuditEventAction.CLIENT_CREATED.name();
        if (action.contains("UPDATE") && action.contains("CLIENT")) return AuditEventAction.CLIENT_UPDATED.name();
        if (action.startsWith("CLIENT_")) {
            return AuditEventAction.CLIENT_ACTION.name();
        }
        if (action.startsWith("ADMIN_")) {
            return normalizeAdminAction(action);
        }
        if (action.contains("BRUTE_FORCE") || action.contains("SUSPICIOUS") || action.contains("SECURITY")) {
            return AuditEventAction.SECURITY_ALERT.name();
        }
        return AuditEventAction.SYSTEM_EVENT.name();
    }

    private String normalizeAdminAction(String action) {
        if (containsAll(action, "CREATE", "USER")) return AuditEventAction.USER_CREATED.name();
        if (containsAll(action, "DELETE", "USER")) return AuditEventAction.USER_DELETED.name();
        if (containsAll(action, "UPDATE", "USER")) return AuditEventAction.USER_UPDATED.name();
        if (action.contains("DISABLE") && action.contains("USER")) return AuditEventAction.USER_DISABLED.name();
        if (action.contains("ENABLE") && action.contains("USER")) return AuditEventAction.USER_ENABLED.name();
        if ((action.contains("ASSIGN") || action.contains("CREATE")) && action.contains("ROLE")) {
            return AuditEventAction.ROLE_ASSIGNED.name();
        }
        if ((action.contains("REMOVE") || action.contains("DELETE")) && action.contains("ROLE")) {
            return AuditEventAction.ROLE_REMOVED.name();
        }
        if ((action.contains("JOIN") || action.contains("ASSIGN") || action.contains("CREATE"))
                && action.contains("GROUP")) {
            return AuditEventAction.GROUP_ASSIGNED.name();
        }
        if ((action.contains("LEAVE") || action.contains("REMOVE") || action.contains("DELETE"))
                && action.contains("GROUP")) {
            return AuditEventAction.GROUP_REMOVED.name();
        }
        return AuditEventAction.ADMIN_ACTION.name();
    }

    private boolean containsAll(String value, String first, String second) {
        return value.contains(first) && value.contains(second);
    }

    private boolean isFailed(String status) {
        return status != null && "FAILED".equalsIgnoreCase(status.trim());
    }
}
