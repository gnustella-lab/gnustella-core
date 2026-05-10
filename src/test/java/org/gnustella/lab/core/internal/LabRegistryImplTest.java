package org.gnustella.lab.core.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.gnustella.lab.core.api.LabHealthCheck;
import org.gnustella.lab.core.api.LabHealthReport;
import org.gnustella.lab.core.api.LabHealthSnapshot;
import org.gnustella.lab.core.api.LabHealthStatus;
import org.gnustella.lab.core.api.LabPluginDescriptor;
import org.junit.jupiter.api.Test;

class LabRegistryImplTest {
    private static final LabPluginDescriptor CORE = new LabPluginDescriptor(
            "gnustella-core",
            "GnustellaCore",
            "0.1.0",
            "Core"
    );

    @Test
    void registersPluginsOnce() {
        LabRegistryImpl registry = new LabRegistryImpl(CORE);
        LabPluginDescriptor plugin = new LabPluginDescriptor(
                "example-plugin",
                "ExamplePlugin",
                "1.0.0",
                "Example"
        );

        assertTrue(registry.registerPlugin(plugin));
        assertFalse(registry.registerPlugin(plugin));
        assertEquals(2, registry.plugins().size());
        assertTrue(registry.plugin("example-plugin").isPresent());
    }

    @Test
    void doesNotUnregisterCorePlugin() {
        LabRegistryImpl registry = new LabRegistryImpl(CORE);

        assertFalse(registry.unregisterPlugin("gnustella-core"));
        assertTrue(registry.plugin("gnustella-core").isPresent());
    }

    @Test
    void collectsHealthSnapshots() {
        LabRegistryImpl registry = new LabRegistryImpl(CORE);

        assertTrue(registry.registerHealthCheck(CORE.id(), new StaticHealthCheck("runtime")));

        List<LabHealthSnapshot> snapshots = registry.healthSnapshots().stream().toList();
        assertEquals(1, snapshots.size());
        assertEquals(CORE.id(), snapshots.getFirst().pluginId());
        assertEquals("runtime", snapshots.getFirst().checkId());
        assertEquals(LabHealthStatus.OK, snapshots.getFirst().report().status());
    }

    @Test
    void convertsHealthCheckExceptionIntoErrorReport() {
        LabRegistryImpl registry = new LabRegistryImpl(CORE);

        assertTrue(registry.registerHealthCheck(CORE.id(), new BrokenHealthCheck()));

        LabHealthSnapshot snapshot = registry.healthSnapshots().iterator().next();
        assertEquals("broken", snapshot.checkId());
        assertEquals(LabHealthStatus.ERROR, snapshot.report().status());
        assertEquals(IllegalStateException.class.getName(), snapshot.report().details().get("exception"));
    }

    private record StaticHealthCheck(String id) implements LabHealthCheck {
        @Override
        public LabHealthReport check() {
            return LabHealthReport.ok("online");
        }
    }

    private static final class BrokenHealthCheck implements LabHealthCheck {
        @Override
        public String id() {
            return "broken";
        }

        @Override
        public LabHealthReport check() {
            throw new IllegalStateException("boom");
        }
    }
}
