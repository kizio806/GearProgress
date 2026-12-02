package io.github.kizio806.gearprogress.platform.paper;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.github.kizio806.gearprogress.platform.bukkit.testutil.MockBukkitSetup;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventManager;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@DisplayName("PaperBootstrap Unit Tests")
class PaperBootstrapTest {

  @TempDir Path tempDir;

  @BeforeAll
  static void beforeAll() {
    MockBukkitSetup.ensureInitialized();
  }

  @Test
  @DisplayName("PaperBootstrap enables and disables cleanly")
  void testBootstrapEnableAndDisable() throws Exception {
    JavaPlugin plugin = mock(JavaPlugin.class);
    Server server = Bukkit.getServer();
    Logger logger = Logger.getLogger("PaperBootstrapTest");

    when(plugin.getDataFolder()).thenReturn(tempDir.toFile());
    when(plugin.getServer()).thenReturn(server);
    when(plugin.getLogger()).thenReturn(logger);

    String configContent = "schema-version: 1\ndefault-locale: en-US\ncheck-interval-seconds: 1\n";
    String equipmentContent =
        "schema-version: 1\ncategories:\n  armor:\n    leather:\n      unlock:\n        method: always\n";
    String timersContent = "schema-version: 1\nserver-start-epoch: \"2026-11-20T20:00:00Z\"\n";
    String storageContent = "schema-version: 1\ntype: sqlite\n";
    String localeContent =
        "schema-version: 1\ngeneral:\n  prefix: '[GP] '\n  plugin-reloaded: 'Reloaded'\n";

    when(plugin.getResource("config.yml"))
        .thenReturn(new ByteArrayInputStream(configContent.getBytes(StandardCharsets.UTF_8)));
    when(plugin.getResource("equipment.yml"))
        .thenReturn(new ByteArrayInputStream(equipmentContent.getBytes(StandardCharsets.UTF_8)));
    when(plugin.getResource("timers.yml"))
        .thenReturn(new ByteArrayInputStream(timersContent.getBytes(StandardCharsets.UTF_8)));
    when(plugin.getResource("storage.yml"))
        .thenReturn(new ByteArrayInputStream(storageContent.getBytes(StandardCharsets.UTF_8)));
    when(plugin.getResource("locales/en-US.yml"))
        .thenReturn(new ByteArrayInputStream(localeContent.getBytes(StandardCharsets.UTF_8)));
    when(plugin.getResource("locales/pl-PL.yml"))
        .thenReturn(new ByteArrayInputStream(localeContent.getBytes(StandardCharsets.UTF_8)));

    PluginLifecycleEventManager lifecycleManager = mock(PluginLifecycleEventManager.class);
    when(plugin.getLifecycleManager()).thenReturn(lifecycleManager);
    org.mockito.Mockito.doAnswer(
            invocation -> {
              io.papermc.paper.plugin.lifecycle.event.handler.LifecycleEventHandler<
                      io.papermc.paper.plugin.lifecycle.event.registrar.RegistrarEvent<
                          io.papermc.paper.command.brigadier.Commands>>
                  handler = invocation.getArgument(1);
              RegistrarTestEvent mockEvent = mock(RegistrarTestEvent.class);
              io.papermc.paper.command.brigadier.Commands mockRegistrar =
                  mock(io.papermc.paper.command.brigadier.Commands.class);
              when(mockEvent.registrar()).thenReturn(mockRegistrar);
              handler.run(mockEvent);
              return null;
            })
        .when(lifecycleManager)
        .registerEventHandler(any(), any());

    PaperBootstrap bootstrap = new PaperBootstrap(plugin);
    bootstrap.onEnable();

    assertNotNull(bootstrap.application());

    bootstrap.onDisable();
    assertNull(bootstrap.application());
  }

  @Test
  @DisplayName("PaperBootstrap hooks into PlaceholderAPI when enabled")
  void testBootstrapPlaceholderApiHook() throws Exception {
    JavaPlugin plugin = mock(JavaPlugin.class);
    Server server = Bukkit.getServer();
    Logger logger = Logger.getLogger("PaperBootstrapTest");

    when(plugin.getDataFolder()).thenReturn(tempDir.toFile());
    when(plugin.getServer()).thenReturn(server);
    when(plugin.getLogger()).thenReturn(logger);

    String configContent = "schema-version: 1\ndefault-locale: en-US\ncheck-interval-seconds: 1\n";
    String equipmentContent =
        "schema-version: 1\ncategories:\n  armor:\n    leather:\n      unlock:\n        method: always\n";
    String timersContent = "schema-version: 1\nserver-start-epoch: \"2026-11-20T20:00:00Z\"\n";
    String storageContent = "schema-version: 1\ntype: sqlite\n";
    String localeContent =
        "schema-version: 1\ngeneral:\n  prefix: '[GP] '\n  plugin-reloaded: 'Reloaded'\n";

    when(plugin.getResource("config.yml"))
        .thenReturn(new ByteArrayInputStream(configContent.getBytes(StandardCharsets.UTF_8)));
    when(plugin.getResource("equipment.yml"))
        .thenReturn(new ByteArrayInputStream(equipmentContent.getBytes(StandardCharsets.UTF_8)));
    when(plugin.getResource("timers.yml"))
        .thenReturn(new ByteArrayInputStream(timersContent.getBytes(StandardCharsets.UTF_8)));
    when(plugin.getResource("storage.yml"))
        .thenReturn(new ByteArrayInputStream(storageContent.getBytes(StandardCharsets.UTF_8)));
    when(plugin.getResource("locales/en-US.yml"))
        .thenReturn(new ByteArrayInputStream(localeContent.getBytes(StandardCharsets.UTF_8)));
    when(plugin.getResource("locales/pl-PL.yml"))
        .thenReturn(new ByteArrayInputStream(localeContent.getBytes(StandardCharsets.UTF_8)));

    PluginLifecycleEventManager lifecycleManager = mock(PluginLifecycleEventManager.class);
    when(plugin.getLifecycleManager()).thenReturn(lifecycleManager);
    org.mockito.Mockito.doThrow(new RuntimeException("Simulated command registration failure"))
        .when(lifecycleManager)
        .registerEventHandler(any(), any());

    Plugin mockPapi = mock(Plugin.class);
    when(mockPapi.isEnabled()).thenReturn(true);
    MockBukkitSetup.registerPlugin("PlaceholderAPI", mockPapi);
    try {
      PaperBootstrap bootstrap = new PaperBootstrap(plugin);
      bootstrap.onEnable();
      assertNotNull(bootstrap.application());

      bootstrap.onDisable();
      assertNull(bootstrap.application());
    } finally {
      MockBukkitSetup.registerPlugin("PlaceholderAPI", null);
    }
  }

  @Test
  @DisplayName("PaperBootstrap onDisable without onEnable and null constructor checks")
  void testOnDisableWithoutEnableAndNullChecks() {
    JavaPlugin plugin = mock(JavaPlugin.class);
    when(plugin.getLogger()).thenReturn(Logger.getLogger("PaperBootstrapTest"));

    PaperBootstrap bootstrap = new PaperBootstrap(plugin);
    bootstrap.onDisable();
    assertNull(bootstrap.application());

    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> new PaperBootstrap(null));
  }

  private interface PluginLifecycleEventManager extends LifecycleEventManager<Plugin> {}

  private interface RegistrarTestEvent
      extends io.papermc.paper.plugin.lifecycle.event.registrar.RegistrarEvent<
          io.papermc.paper.command.brigadier.Commands> {}
}
