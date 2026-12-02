package io.github.kizio806.gearprogress.platform.bukkit.event;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.github.kizio806.gearprogress.core.model.category.EquipmentCategory;
import io.github.kizio806.gearprogress.core.model.tier.TierKey;
import io.github.kizio806.gearprogress.core.model.unlock.UnlockMethod;
import org.bukkit.Server;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("BukkitEventPublisher Unit Tests")
class BukkitEventPublisherTest {

  private Server server;
  private PluginManager pluginManager;
  private BukkitEventPublisher publisher;

  @BeforeEach
  void setUp() {
    server = mock(Server.class);
    pluginManager = mock(PluginManager.class);
    when(server.getPluginManager()).thenReturn(pluginManager);
    publisher = new BukkitEventPublisher(server);
  }

  @Test
  @DisplayName("Publishes EquipmentUnlockEvent via PluginManager")
  void testPublishUnlock() {
    TierKey key = TierKey.of(EquipmentCategory.ARMOR, "diamond");
    publisher.publishUnlock(key, UnlockMethod.TIMER, "Timer");

    verify(pluginManager).callEvent(any(EquipmentUnlockEvent.class));
  }

  @Test
  @DisplayName("Publishes EquipmentLockEvent via PluginManager")
  void testPublishLock() {
    TierKey key = TierKey.of(EquipmentCategory.WEAPONS, "diamond");
    publisher.publishLock(key, "Admin");

    verify(pluginManager).callEvent(any(EquipmentLockEvent.class));
  }

  @Test
  @DisplayName("publishEnchantmentAllowed validates arguments and executes without error")
  void testPublishEnchantmentAllowed() {
    TierKey key = TierKey.of(EquipmentCategory.WEAPONS, "diamond");
    publisher.publishEnchantmentAllowed(key, true, "Admin");
    org.mockito.Mockito.verifyNoInteractions(pluginManager);
  }

  @Test
  @DisplayName("Null arguments are rejected")
  void testNullChecks() {
    TierKey key = TierKey.of(EquipmentCategory.WEAPONS, "diamond");
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> new BukkitEventPublisher(null));
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class,
        () -> publisher.publishUnlock(null, UnlockMethod.TIMER, "Admin"));
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> publisher.publishUnlock(key, null, "Admin"));
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> publisher.publishUnlock(key, UnlockMethod.TIMER, null));
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> publisher.publishLock(null, "Admin"));
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> publisher.publishLock(key, null));
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> publisher.publishEnchantmentAllowed(null, true, "Admin"));
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> publisher.publishEnchantmentAllowed(key, true, null));
  }
}
