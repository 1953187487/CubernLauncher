/*
 * Cubern Launcher
 * Copyright (C) 2025-2026 MovTery and contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package com.movtery.zalithlauncher.bridge;

import androidx.annotation.Keep;

/**
 * 1.0.4-patch: 委托给上游包名的 JNI 桥接类，修复 UnsatisfiedLinkError。
 * 应用包名保持 com.cubern.launcher 不变。
 */
@Keep
public final class LoggerBridge {
    @Keep public static void start(String filePath) {
        com.movtery.zalithlauncher.bridge.LoggerBridge.start(filePath);
    }

    @Keep public static void append(String log) {
        com.movtery.zalithlauncher.bridge.LoggerBridge.append(log);
    }

    @Keep public static void setListener(EventLogListener listener) {
        com.movtery.zalithlauncher.bridge.LoggerBridge.setListener(
            new com.movtery.zalithlauncher.bridge.LoggerBridge.EventLogListener() {
                @Override public void onEventLogged(String text) { listener.onEventLogged(text); }
            }
        );
    }

    @Keep
    public interface EventLogListener {
        @Keep
        void onEventLogged(String text);
    }

    public static void appendTitle(String title) {
        append("==================== " + title + " ====================");
    }

    public static void appendInfo(String info) {
        append("▷ " + info);
    }
}
