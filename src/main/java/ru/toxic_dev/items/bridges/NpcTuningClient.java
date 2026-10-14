package ru.toxic_dev.items.bridges;

public final class NpcTuningClient {
    private static NpcTuningClientBridge bridge = NpcTuningClientBridge.NOOP;

    private NpcTuningClient() {}

    public static void setBridge(NpcTuningClientBridge impl) {
        bridge = impl;
    }

    public static NpcTuningClientBridge get() {
        return bridge;
    }
}