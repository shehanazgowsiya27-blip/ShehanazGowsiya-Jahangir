package com.n26.monefy.config;

import org.aeonbits.owner.Config;

/**
 * Typed configuration interface backed by config.properties.
 * OWNER library maps each method to a property key, eliminating
 * stringly-typed System.getProperty() calls throughout the framework.
 */
@Config.Sources({
    "system:properties",
    "classpath:config.properties"
})
public interface AppConfig extends Config {

    @Key("appium.server.url")
    @DefaultValue("http://127.0.0.1:4723")
    String appiumServerUrl();

    @Key("app.package")
    @DefaultValue("com.monefy.app.lite")
    String appPackage();

    @Key("app.activity")
    @DefaultValue("com.monefy.app.lite.MainActivity_")
    String appActivity();

    @Key("device.name")
    @DefaultValue("Pixel_6_API_33")
    String deviceName();

    @Key("platform.version")
    @DefaultValue("13.0")
    String platformVersion();

    @Key("implicit.wait.seconds")
    @DefaultValue("10")
    int implicitWaitSeconds();

    @Key("explicit.wait.seconds")
    @DefaultValue("15")
    int explicitWaitSeconds();

    @Key("new.command.timeout.seconds")
    @DefaultValue("90")
    int newCommandTimeout();

    @Key("app.path")
    @DefaultValue("")
    String appPath();

    @Key("auto.grant.permissions")
    @DefaultValue("true")
    boolean autoGrantPermissions();
}
