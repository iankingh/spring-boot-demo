package com.xkcoding.websocket.model.server;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class JvmTest {

    @Test
    void reportsRuntimeUsingMilliseconds() {
        assertFalse(new Jvm().getRunTime().contains("-"));
    }
}
