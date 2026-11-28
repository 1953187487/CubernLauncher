/*
 * Cubern Launcher - JNI compatibility bridge
 * Native library (libpojav) exports JNI symbols with the upstream package name.
 * This class preserves the upstream package so JNI resolves correctly,
 * while the application package remains com.cubern.launcher.
 */
package com.movtery.zalithlauncher.bridge;

import androidx.annotation.Keep;

@Keep
public final class LoggerBridge {
    @Keep public static native void start(String filePath);
    @Keep public static native void append(String log);
    @Keep public static native void setListener(EventLogListener listener);

    @Keep
    public interface EventLogListener {
        @Keep
        void onEventLogged(String text);
    }

    static {
        com.movtery.zalithlauncher.bridge.NativeLibraryLoader.loadPojavLib();
    }
}
