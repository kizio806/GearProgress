package io.github.kizio806.gearprogress.platform.bukkit.util;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@DisplayName("BukkitResourceExtractor Unit Tests")
class BukkitResourceExtractorTest {

  @TempDir Path tempDir;

  @Test
  @DisplayName("Extracts all default resources when files do not exist")
  void testExtractDefaultResources() {
    Plugin plugin = mock(Plugin.class);
    when(plugin.getLogger()).thenReturn(Logger.getLogger("TestLogger"));
    when(plugin.getResource(anyString()))
        .thenAnswer(
            inv ->
                new ByteArrayInputStream("schema-version: 1\n".getBytes(StandardCharsets.UTF_8)));

    BukkitResourceExtractor.extractDefaultResources(plugin, tempDir);

    assertTrue(Files.exists(tempDir.resolve("config.yml")));
    assertTrue(Files.exists(tempDir.resolve("equipment.yml")));
    assertTrue(Files.exists(tempDir.resolve("timers.yml")));
    assertTrue(Files.exists(tempDir.resolve("storage.yml")));
    assertTrue(Files.exists(tempDir.resolve("locales/en-US.yml")));
    assertTrue(Files.exists(tempDir.resolve("locales/pl-PL.yml")));
  }

  @Test
  @DisplayName("Does not overwrite existing resources or fail for missing bundled resources")
  void testExistingAndMissingResources() throws IOException {
    Plugin plugin = mock(Plugin.class);
    Path existing = tempDir.resolve("config.yml");
    Files.writeString(existing, "custom: true\n", StandardCharsets.UTF_8);
    when(plugin.getResource("config.yml"))
        .thenReturn(new ByteArrayInputStream("default: true\n".getBytes(StandardCharsets.UTF_8)));
    when(plugin.getResource("equipment.yml")).thenReturn(null);
    when(plugin.getResource("timers.yml")).thenReturn(null);
    when(plugin.getResource("storage.yml")).thenReturn(null);
    when(plugin.getResource("locales/en-US.yml")).thenReturn(null);
    when(plugin.getResource("locales/pl-PL.yml")).thenReturn(null);

    BukkitResourceExtractor.extractDefaultResources(plugin, tempDir);

    assertEquals("custom: true\n", Files.readString(existing, StandardCharsets.UTF_8));
    verify(plugin).getResource("equipment.yml");
    assertTrue(Files.notExists(tempDir.resolve("equipment.yml")));
  }

  @Test
  @DisplayName("Logs and continues when a bundled resource cannot be copied")
  void testCopyResourceIoFailure() {
    Plugin plugin = mock(Plugin.class);
    java.util.logging.Logger logger = mock(java.util.logging.Logger.class);
    when(plugin.getLogger()).thenReturn(logger);
    when(plugin.getResource(anyString()))
        .thenReturn(
            new InputStream() {
              @Override
              public int read() throws IOException {
                throw new IOException("simulated read failure");
              }

              @Override
              public int read(byte[] bytes, int offset, int length) throws IOException {
                throw new IOException("simulated read failure");
              }
            });

    assertDoesNotThrow(() -> BukkitResourceExtractor.extractDefaultResources(plugin, tempDir));

    verify(logger, org.mockito.Mockito.atLeastOnce())
        .warning(org.mockito.ArgumentMatchers.contains("Could not extract bundled resource"));
  }

  @Test
  @DisplayName("Rejects null plugin and data directory")
  void testNullArguments() {
    Plugin plugin = mock(Plugin.class);

    assertThrows(
        NullPointerException.class,
        () -> BukkitResourceExtractor.extractDefaultResources(null, tempDir));
    assertThrows(
        NullPointerException.class,
        () -> BukkitResourceExtractor.extractDefaultResources(plugin, null));
  }

  @Test
  @DisplayName("Handles empty relative path where target parent is null")
  void testExtractWithEmptyRelativePath() throws IOException {
    Plugin plugin = mock(Plugin.class);
    when(plugin.getLogger()).thenReturn(Logger.getLogger("TestLogger"));
    when(plugin.getResource("config.yml"))
        .thenReturn(new ByteArrayInputStream("test".getBytes(StandardCharsets.UTF_8)));
    when(plugin.getResource("equipment.yml")).thenReturn(null);
    when(plugin.getResource("timers.yml")).thenReturn(null);
    when(plugin.getResource("storage.yml")).thenReturn(null);
    when(plugin.getResource("locales/en-US.yml")).thenReturn(null);
    when(plugin.getResource("locales/pl-PL.yml")).thenReturn(null);

    Path createdFile = Path.of("config.yml");
    boolean existedBefore = Files.exists(createdFile);
    try {
      BukkitResourceExtractor.extractDefaultResources(plugin, Path.of(""));
      assertTrue(Files.exists(createdFile));
    } finally {
      if (!existedBefore) {
        Files.deleteIfExists(createdFile);
      }
    }
  }
}
