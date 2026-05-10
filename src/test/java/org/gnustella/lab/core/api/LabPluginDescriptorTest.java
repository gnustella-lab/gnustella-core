package org.gnustella.lab.core.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LabPluginDescriptorTest {
    @Test
    void normalizesPluginId() {
        LabPluginDescriptor descriptor = new LabPluginDescriptor(
                "Example.Plugin",
                "Example Plugin",
                "1.0.0",
                "  Example description  "
        );

        assertEquals("example.plugin", descriptor.id());
        assertEquals("Example description", descriptor.description());
    }

    @Test
    void rejectsInvalidPluginId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new LabPluginDescriptor("x", "Example", "1.0.0", "")
        );
    }

    @Test
    void rejectsBlankNameAndVersion() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new LabPluginDescriptor("example-plugin", " ", "1.0.0", "")
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new LabPluginDescriptor("example-plugin", "Example", " ", "")
        );
    }
}
