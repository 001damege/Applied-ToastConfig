package io.github.damege.ae2cts.core;

@SuppressWarnings({"unused", "InstantiationOfUtilityClass"})
public final class AECTSConfig {
    private static volatile AECTSConfig instance;

    public static void load() {
        if (instance == null) {
            synchronized (AECTSConfig.class) {
                if (instance == null) {
                    instance = new AECTSConfig();
                }
            }
        }
    }

    public static AECTSConfig getInstance() {
        AECTSConfig result = instance;
        if (result == null) {
            synchronized (AECTSConfig.class) {
                result = instance;
                if (result == null) {
                    instance = result = new AECTSConfig();
                }
            }
        }
        return result;
    }

    private AECTSConfig() {
    }
}
