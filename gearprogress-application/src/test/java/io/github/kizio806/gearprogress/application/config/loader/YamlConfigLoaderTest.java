package io.github.kizio806.gearprogress.application.config.loader;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.kizio806.gearprogress.application.config.spec.EquipmentConfigSpec;
import io.github.kizio806.gearprogress.application.config.spec.PluginConfigSpec;
import io.github.kizio806.gearprogress.application.config.spec.StorageConfigSpec;
import io.github.kizio806.gearprogress.application.config.spec.TimersConfigSpec;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.Test;

class YamlConfigLoaderTest {

  private final YamlConfigLoader loader = new YamlConfigLoader();

  @Test
  void testParsePluginSpec() {
    String yaml =
        """
        locale: "pl-PL"
        timer-check-interval-ticks: 40
        notifications:
          broadcast-unlocks: false
          action-bar-on-blocked: true
          chat-message-on-blocked: false
          blocked-sound: "block.anvil.land"
        bypass:
          enable-permission-bypass: true
          permission: "custom.bypass"
        """;

    Map<String, Object> map = loader.parseMap(yaml);
    PluginConfigSpec spec = loader.parsePluginSpec(map);

    assertEquals("pl-PL", spec.locale());
    assertEquals(40L, spec.timerCheckIntervalTicks());
    assertFalse(spec.broadcastUnlocks());
    assertTrue(spec.actionBarOnBlocked());
    assertFalse(spec.chatMessageOnBlocked());
    assertEquals("block.anvil.land", spec.blockedSound());
    assertTrue(spec.enableBypass());
    assertEquals("custom.bypass", spec.bypassPermission());
  }

  @Test
  void testPluginSpecDefaultsAndInvalidInterval() {
    PluginConfigSpec defaults = loader.parsePluginSpec(Map.of());
    assertEquals(PluginConfigSpec.defaults(), defaults);

    PluginConfigSpec normalized = loader.parsePluginSpec(Map.of("timer-check-interval-ticks", 0));
    assertEquals(20L, normalized.timerCheckIntervalTicks());

    Map<String, Object> invalidTypes = new java.util.HashMap<>();
    Map<String, Object> notif = new java.util.HashMap<>();
    notif.put("broadcast-unlocks", "not-a-bool");
    notif.put("action-bar-on-blocked", 123);
    notif.put("chat-message-on-blocked", "no");
    notif.put("blocked-sound", null);
    invalidTypes.put("notifications", notif);

    Map<String, Object> bypass = new java.util.HashMap<>();
    bypass.put("enable-permission-bypass", "not-a-bool");
    bypass.put("permission", null);
    invalidTypes.put("bypass", bypass);

    PluginConfigSpec fallback = loader.parsePluginSpec(invalidTypes);
    assertEquals(PluginConfigSpec.defaults(), fallback);
  }

  @Test
  void testParseEquipmentSpec() {
    String yaml =
        """
        armor:
          iron:
            unlock-method: always
            allow-enchantments: false
          diamond:
            unlock-method:
              type: timer
              after: "7d"
            allow-enchantments: true
            restrictions:
              craft: true
              equip: true
        """;

    Map<String, Object> map = loader.parseMap(yaml);
    EquipmentConfigSpec spec = loader.parseEquipmentSpec(map);

    assertTrue(spec.categories().containsKey("armor"));
    var armorTiers = spec.categories().get("armor").tiers();
    assertEquals(2, armorTiers.size());
    assertTrue(armorTiers.containsKey("iron"));
    assertTrue(armorTiers.containsKey("diamond"));

    var diamondSpec = armorTiers.get("diamond");
    assertEquals("timer", diamondSpec.unlockMethodType());
    assertEquals("7d", diamondSpec.timerAfter().orElseThrow());
    assertTrue(diamondSpec.allowEnchantments());
    assertTrue(diamondSpec.restrictions().get("craft"));
    assertTrue(diamondSpec.restrictions().get("equip"));
  }

  @Test
  void testParseTimersSpec() {
    String yaml =
        """
        server-start-epoch: "2026-11-20T10:00:00Z"
        timers:
          armor:diamond:
            paused: true
            accumulated-seconds: 3600
        """;

    Map<String, Object> map = loader.parseMap(yaml);
    TimersConfigSpec spec = loader.parseTimersSpec(map, Instant.now());

    assertEquals(Instant.parse("2026-11-20T10:00:00Z"), spec.serverStartEpoch());
    assertTrue(spec.pausedStates().get("armor:diamond"));
    assertEquals(3600L, spec.accumulatedSeconds().get("armor:diamond"));
  }

  @Test
  void testParseStorageSpec() {
    String yaml =
        """
        storage:
          type: "sqlite"
          file: "custom/db.sqlite"
          pool:
            maximum-pool-size: 2
            connection-timeout-ms: 8000
        """;

    Map<String, Object> map = loader.parseMap(yaml);
    StorageConfigSpec spec = loader.parseStorageSpec(map);

    assertEquals("sqlite", spec.type());
    assertEquals("custom/db.sqlite", spec.file());
    assertEquals(2, spec.maxPoolSize());
    assertEquals(8000L, spec.connectionTimeoutMs());
  }

  @Test
  void testYamlLoaderEdgeCasesAndFallbacks() throws Exception {
    assertTrue(loader.parseMap("").isEmpty());
    assertTrue(loader.parseMap(null).isEmpty());
    assertTrue(loader.parseMap("- item1\n- item2").isEmpty());

    assertTrue(loader.loadFile(java.nio.file.Path.of("non_existent_file.yml")).isEmpty());

    Instant now = Instant.now();
    TimersConfigSpec fallbackSpec =
        loader.parseTimersSpec(Map.of("server-start-epoch", "not-a-date"), now);
    assertEquals(now, fallbackSpec.serverStartEpoch());

    StorageConfigSpec defaultStorage = loader.parseStorageSpec(Map.of());
    assertEquals("sqlite", defaultStorage.type());
    assertEquals("data/gearprogress.db", defaultStorage.file());
  }

  @Test
  void testLoadResource() throws Exception {
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> loader.loadResource(null));
    org.junit.jupiter.api.Assertions.assertThrows(
        java.io.IOException.class, () -> loader.loadResource("/non_existent_resource.yml"));

    Map<String, Object> map = loader.loadResource("/locales/en-US.yml");
    assertFalse(map.isEmpty());
  }

  @Test
  void testParseEquipmentSpecMalformedAndEdgeCases() {
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> loader.parseEquipmentSpec(null));

    String yaml =
        """
        schema-version: 1
        not_a_map_category: "string-value"
        armor:
          not_a_map_tier: 12345
          netherite:
            unlock-method:
              type: date
              value: "2026-12-01T00:00:00Z"
            allow-enchantments: "not-a-boolean"
            restrictions: "not-a-map"
          diamond:
            unlock-method:
              invalid: true
        """;

    Map<String, Object> map = loader.parseMap(yaml);
    EquipmentConfigSpec spec = loader.parseEquipmentSpec(map);

    assertFalse(spec.categories().containsKey("schema-version"));
    assertFalse(spec.categories().containsKey("not_a_map_category"));
    assertTrue(spec.categories().containsKey("armor"));

    var armorTiers = spec.categories().get("armor").tiers();
    assertFalse(armorTiers.containsKey("not_a_map_tier"));
    assertTrue(armorTiers.containsKey("netherite"));
    assertTrue(armorTiers.containsKey("diamond"));

    var netherite = armorTiers.get("netherite");
    assertEquals("date", netherite.unlockMethodType());
    assertEquals("2026-12-01T00:00:00Z", netherite.dateValue().orElseThrow());
    assertTrue(netherite.allowEnchantments()); // fallback default true
    assertTrue(netherite.restrictions().isEmpty());

    var diamond = armorTiers.get("diamond");
    assertEquals("always", diamond.unlockMethodType()); // fallback default "always"
  }

  @Test
  void testParseStorageSpecDefaultsAndMalformedPool() {
    // Storage with null type and null file, fallback to defaults
    Map<String, Object> storageMap = new java.util.HashMap<>();
    Map<String, Object> subMap = new java.util.HashMap<>();
    subMap.put("type", null);
    subMap.put("file", null);
    subMap.put("pool", Map.of("maximum-pool-size", "not-a-number", "connection-timeout-ms", "bad"));
    storageMap.put("storage", subMap);

    StorageConfigSpec spec = loader.parseStorageSpec(storageMap);
    assertEquals("sqlite", spec.type());
    assertEquals("data/gearprogress.db", spec.file());
    assertEquals(1, spec.maxPoolSize());
    assertEquals(5000L, spec.connectionTimeoutMs());

    StorageConfigSpec nonMapPool =
        loader.parseStorageSpec(Map.of("storage", Map.of("pool", "not-a-map")));
    assertEquals(1, nonMapPool.maxPoolSize());
    assertEquals(5000L, nonMapPool.connectionTimeoutMs());
  }

  @Test
  void testParseTimersSpecMalformedEntries() {
    String yaml =
        """
        timers:
          bad_entry: "not-a-map"
          entry2:
            paused: "not-a-boolean"
            accumulated-seconds: "not-a-number"
        """;
    Map<String, Object> map = loader.parseMap(yaml);
    TimersConfigSpec spec = loader.parseTimersSpec(map, Instant.now());
    assertTrue(spec.pausedStates().isEmpty());
    assertTrue(spec.accumulatedSeconds().isEmpty());
  }

  @Test
  void testParseMapNullKey() {
    String yaml =
        """
        null: "value"
        valid: "ok"
        """;
    Map<String, Object> map = loader.parseMap(yaml);
    assertFalse(map.containsKey("null"));
    assertEquals("ok", map.get("valid"));
  }

  @Test
  void testNullChecks() {
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> loader.loadFile(null));
  }
}
