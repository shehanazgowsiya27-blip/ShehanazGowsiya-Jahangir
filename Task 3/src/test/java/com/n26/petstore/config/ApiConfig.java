package com.n26.petstore.config;

import org.aeonbits.owner.Config;

/**
 * Typed configuration for the Petstore API test suite.
 * All properties can be overridden via -D system properties,
 * making the suite runnable in any environment without code changes.
 */
@Config.Sources({
    "system:properties",
    "classpath:config.properties"
})
public interface ApiConfig extends Config {

    @Key("base.uri")
    @DefaultValue("https://petstore.swagger.io/v2")
    String baseUri();

    @Key("request.timeout.ms")
    @DefaultValue("10000")
    int requestTimeoutMs();

    @Key("log.requests")
    @DefaultValue("false")
    boolean logRequests();

    @Key("log.responses")
    @DefaultValue("false")
    boolean logResponses();
}
