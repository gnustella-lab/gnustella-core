package org.gnustella.lab.core.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class LabSettingsTest {
    @Test
    void usesDefaultsForBlankValues() {
        LabSettings settings = LabSettings.fromValues(" ", " ", true);

        assertEquals("gnustella-lab", settings.ecosystemId());
        assertEquals("Gnustella Lab", settings.displayName());
        assertTrue(settings.showPlatformDetails());
    }

    @Test
    void normalizesConfiguredEcosystemId() {
        LabSettings settings = LabSettings.fromValues("Gnustella.Custom", "  Custom Lab  ", false);

        assertEquals("gnustella.custom", settings.ecosystemId());
        assertEquals("Custom Lab", settings.displayName());
        assertFalse(settings.showPlatformDetails());
    }
}
