package com.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MarModTest {
    @Test
    void testModId() {
        assertEquals("marmod", MarMod.MOD_ID);
    }
    
    @Test
    void testLoggerExists() {
        assertNotNull(MarMod.LOGGER);
    }
}
