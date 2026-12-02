package io.github.kizio806.gearprogress.application.config.locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class LocaleCatalogTest {

  @Test
  void testCatalogLookupAndFallback() {
    Map<String, String> english =
        Map.of(
            "cmd.help", "Help message",
            "cmd.reload", "Reloaded successfully");

    Map<String, String> polish = Map.of("cmd.help", "Wiadomosc pomocy");

    LocaleCatalog catalog = new LocaleCatalog("pl-PL", english, polish);

    assertEquals("pl-PL", catalog.selectedLocale());
    assertEquals("Wiadomosc pomocy", catalog.message("cmd.help"));
    // Fallback to English for missing key
    assertEquals("Reloaded successfully", catalog.message("cmd.reload"));
    // Missing in both
    assertTrue(catalog.message("cmd.nonexistent").contains("missing message"));
  }

  @Test
  void testPlaceholders() {
    LocaleCatalog catalog =
        LocaleCatalog.of(Map.of("alert.unlock", "Tier %tier% in %category% has unlocked!"));

    String formatted =
        catalog.message(
            "alert.unlock",
            Map.of(
                "tier", "Diamond",
                "category", "Armor"));

    assertEquals("Tier Diamond in Armor has unlocked!", formatted);
  }

  @Test
  void testPlaceholdersEdgeCases() {
    LocaleCatalog catalog = LocaleCatalog.of(Map.of("msg", "Value is %val%"));

    // null placeholders map
    assertEquals("Value is %val%", catalog.message("msg", (Map<String, ?>) null));

    // empty placeholders map
    assertEquals("Value is %val%", catalog.message("msg", Map.of()));

    // placeholders with null key or null value
    java.util.Map<String, Object> mapWithNulls = new java.util.HashMap<>();
    mapWithNulls.put(null, "ignored");
    mapWithNulls.put("val", null);
    mapWithNulls.put("other", "ok");
    assertEquals("Value is %val%", catalog.message("msg", mapWithNulls));

    mapWithNulls.put("val", 123);
    assertEquals("Value is 123", catalog.message("msg", mapWithNulls));
  }

  @Test
  void testKeysAndEnglishLocale() {
    LocaleCatalog catalog = LocaleCatalog.of(Map.of("a", "1", "b", "2"));
    assertEquals("en-US", LocaleCatalog.englishLocale());
    assertEquals(java.util.Set.of("a", "b"), catalog.keys());
  }

  @Test
  void testNullChecks() {
    LocaleCatalog catalog = LocaleCatalog.of(Map.of("a", "1"));
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> LocaleCatalog.of(null));
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> catalog.message(null));
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> new LocaleCatalog(null, Map.of(), Map.of()));
  }
}
