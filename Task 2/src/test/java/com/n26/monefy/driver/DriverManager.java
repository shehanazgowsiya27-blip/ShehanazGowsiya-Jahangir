package com.n26.monefy.driver;

import com.n26.monefy.config.AppConfig;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import lombok.extern.slf4j.Slf4j;
import org.aeonbits.owner.ConfigFactory;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.Properties;

/**
 * Thread-local AndroidDriver manager.
 *
 * Using ThreadLocal ensures each parallel test thread gets its own driver
 * instance — a must-have pattern for CI pipelines running tests concurrently
 * on multiple emulators or BrowserStack/Firebase Test Lab devices.
 */
@Slf4j
public final class DriverManager {

    private static final ThreadLocal<AndroidDriver> DRIVER_THREAD_LOCAL = new ThreadLocal<>();
    private static final AppConfig CONFIG = loadConfig();

    private static AppConfig loadConfig() {
        Properties props = new Properties();
        // Explicitly load config.properties from classpath so OWNER never silently falls
        // back to @DefaultValue when the file has encoding issues or classpath edge cases.
        try (InputStream is = DriverManager.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (is != null) {
                props.load(is);
            }
        } catch (IOException e) {
            // Non-fatal — OWNER will fall back to @DefaultValue / system properties
        }
        // Merge with any -D system-property overrides (system props take precedence)
        System.getProperties().forEach((k, v) -> props.setProperty(k.toString(), v.toString()));
        return ConfigFactory.create(AppConfig.class, props);
    }

    private DriverManager() { /* utility class */ }

    public static AndroidDriver getDriver() {
        AndroidDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver == null) {
            throw new IllegalStateException(
                "Driver has not been initialised for this thread. Call initDriver() first.");
        }
        return driver;
    }

    public static void initDriver() {
        log.info("Initialising AndroidDriver — device: {}, platform: {}",
            CONFIG.deviceName(), CONFIG.platformVersion());

        UiAutomator2Options options = buildOptions();

        try {
            AndroidDriver driver = new AndroidDriver(new URL(CONFIG.appiumServerUrl()), options);
            driver.manage().timeouts()
                  .implicitlyWait(Duration.ofSeconds(CONFIG.implicitWaitSeconds()));
            DRIVER_THREAD_LOCAL.set(driver);
            log.info("AndroidDriver initialised successfully.");
        } catch (MalformedURLException e) {
            throw new RuntimeException("Invalid Appium server URL: " + CONFIG.appiumServerUrl(), e);
        }
    }

    public static void quitDriver() {
        AndroidDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver != null) {
            log.info("Quitting AndroidDriver.");
            driver.quit();
            DRIVER_THREAD_LOCAL.remove();
        }
    }

    private static UiAutomator2Options buildOptions() {
        String appPath = CONFIG.appPath();
        boolean hasSideloadApk = appPath != null && !appPath.isBlank();

        UiAutomator2Options options = new UiAutomator2Options()
            .setDeviceName(CONFIG.deviceName())
            .setPlatformVersion(CONFIG.platformVersion())
            .setAppPackage(CONFIG.appPackage())
            .setAppActivity(CONFIG.appActivity())
            .setAutoGrantPermissions(CONFIG.autoGrantPermissions())
            .setNewCommandTimeout(Duration.ofSeconds(CONFIG.newCommandTimeout()))
            // noReset=true when launching a preinstalled app (no APK side-load);
            // noReset=false when a fresh install is requested via app.path.
            .setNoReset(!hasSideloadApk)
            .setFullReset(false);

        // Skip the UiAutomator2 device-init step that tries to delete hidden_api_policy
        // global settings via adb. On real (non-rooted) devices this requires
        // WRITE_SECURE_SETTINGS — a privileged permission — and fails with a
        // SecurityException (exit code 255). Skipping it has no impact on test
        // reliability; the hidden-API hook is not needed for Monefy automation.
        options.setCapability("appium:skipDeviceInitialization", true);

        // If a local APK path is provided, side-load it; otherwise launch the installed app
        if (hasSideloadApk) {
            options.setApp(appPath);
            log.info("Using local APK: {}", appPath);
        }

        return options;
    }
}
