package com.hhrcore.api_spring.records.utils.error;

/**
 * Public Spring error response
 *
 * @param code Machine-readable error code
 * @param message Public error message in Spanish
 * @author HattoriHanzo-Ronin
 */
public record ApiErrorResponse(String code, String message) {
}
