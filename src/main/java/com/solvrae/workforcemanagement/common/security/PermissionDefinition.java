package com.solvrae.workforcemanagement.common.security;


/**
 * @param name           format {@code resource:action}
 * @param grantedToAdmin diberikan ke role ADMIN saat permission pertama kali didaftarkan
 */
public record PermissionDefinition(String name, String description, boolean grantedToAdmin) {
}
