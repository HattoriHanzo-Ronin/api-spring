package com.hhrcore.api_spring.records.auth;

import com.hhrcore.api_spring.config.AuthProperties;
import com.hhrcore.api_spring.facades.AuthFacade;

/**
 * Web authentication controller dependencies
 *
 * @author HattoriHanzo-Ronin
 */
public record WebAuthDependencies(AuthFacade facade, AuthProperties properties) {
}
