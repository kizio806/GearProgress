package io.github.kizio806.gearprogress.platform.bukkit.action;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.kizio806.gearprogress.application.service.RestrictionQueryService;
import io.github.kizio806.gearprogress.core.model.category.EquipmentCategory;
import io.github.kizio806.gearprogress.core.model.tier.TierKey;
import io.github.kizio806.gearprogress.platform.bukkit.testutil.MockBukkitSetup;
import java.util.Map;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.enchantment.PrepareItemEnchantEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.view.AnvilView;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("EnchantmentRestrictionListener Unit Tests")
class EnchantmentRestrictionListenerTest {

  @BeforeAll
  static void beforeAll() {
    MockBukkitSetup.ensureInitialized();
  }

  private RestrictionQueryService queryService;
  private FeedbackNotifier feedback;
  private EnchantmentRestrictionListener listener;

  @BeforeEach
  void setUp() {
    queryService = mock(RestrictionQueryService.class);
    feedback = mock(FeedbackNotifier.class);
    listener = new EnchantmentRestrictionListener(queryService, feedback);
  }

  @Test
  @DisplayName("PrepareItemEnchant is cancelled when enchantments are forbidden")
  void testPrepareItemEnchantForbidden() {
    PrepareItemEnchantEvent event = mock(PrepareItemEnchantEvent.class);
    Player player = mock(Player.class);
    ItemStack item = mock(ItemStack.class);

    when(event.getEnchanter()).thenReturn(player);
    when(event.getItem()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);
    when(item.getType()).thenReturn(Material.DIAMOND_SWORD);

    TierKey key = TierKey.of(EquipmentCategory.WEAPONS, "diamond");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isEnchantmentForbidden(key)).thenReturn(true);

    listener.onPrepareItemEnchant(event);

    verify(event).setCancelled(true);
    verify(feedback).notifyEnchantmentForbidden(player, key);
  }

  @Test
  @DisplayName("PrepareItemEnchant ignores bypassed and unclassified items")
  void testPrepareItemEnchantBypassedAndUnclassified() {
    PrepareItemEnchantEvent event = mock(PrepareItemEnchantEvent.class);
    Player player = mock(Player.class);
    ItemStack item = mock(ItemStack.class);

    when(event.getEnchanter()).thenReturn(player);
    when(event.getItem()).thenReturn(item);
    when(feedback.canBypass(player)).thenReturn(true, false);
    when(item.getAmount()).thenReturn(1);
    when(item.getType()).thenReturn(Material.STICK);

    listener.onPrepareItemEnchant(event);
    listener.onPrepareItemEnchant(event);

    verify(event, never()).setCancelled(true);
    verifyNoInteractions(queryService);
  }

  @Test
  @DisplayName("PrepareItemEnchant leaves allowed enchantments unchanged")
  void testPrepareItemEnchantAllowed() {
    PrepareItemEnchantEvent event = mock(PrepareItemEnchantEvent.class);
    Player player = mock(Player.class);
    ItemStack item = mock(ItemStack.class);
    TierKey key = TierKey.of(EquipmentCategory.WEAPONS, "diamond");

    when(event.getEnchanter()).thenReturn(player);
    when(event.getItem()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);
    when(item.getType()).thenReturn(Material.DIAMOND_SWORD);
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isEnchantmentForbidden(key)).thenReturn(false);

    listener.onPrepareItemEnchant(event);

    verify(event, never()).setCancelled(true);
    verify(feedback, never()).notifyEnchantmentForbidden(player, key);
  }

  @Test
  @DisplayName("EnchantItemEvent is cancelled when enchantments are forbidden")
  void testEnchantItemForbidden() {
    EnchantItemEvent event = mock(EnchantItemEvent.class);
    Player player = mock(Player.class);
    ItemStack item = mock(ItemStack.class);

    when(event.getEnchanter()).thenReturn(player);
    when(event.getItem()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);
    when(item.getType()).thenReturn(Material.IRON_SWORD);

    TierKey key = TierKey.of(EquipmentCategory.WEAPONS, "iron");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isEnchantmentForbidden(key)).thenReturn(true);

    listener.onEnchantItem(event);

    verify(event).setCancelled(true);
    verify(feedback).notifyEnchantmentForbidden(player, key);
  }

  @Test
  @DisplayName("EnchantItemEvent leaves allowed enchantments unchanged")
  void testEnchantItemAllowed() {
    EnchantItemEvent event = mock(EnchantItemEvent.class);
    Player player = mock(Player.class);
    ItemStack item = mock(ItemStack.class);
    TierKey key = TierKey.of(EquipmentCategory.WEAPONS, "iron");

    when(event.getEnchanter()).thenReturn(player);
    when(event.getItem()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);
    when(item.getType()).thenReturn(Material.IRON_SWORD);
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isEnchantmentForbidden(key)).thenReturn(false);

    listener.onEnchantItem(event);

    verify(event, never()).setCancelled(true);
    verify(feedback, never()).notifyEnchantmentForbidden(player, key);
  }

  @Test
  @DisplayName("EnchantItemEvent ignores an unclassified item")
  void testEnchantItemUnclassified() {
    EnchantItemEvent event = mock(EnchantItemEvent.class);
    Player player = mock(Player.class);
    ItemStack item = mock(ItemStack.class);

    when(event.getEnchanter()).thenReturn(player);
    when(event.getItem()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);
    when(item.getType()).thenReturn(Material.STICK);
    when(feedback.canBypass(player)).thenReturn(false);

    listener.onEnchantItem(event);

    verify(event, never()).setCancelled(true);
    verifyNoInteractions(queryService);
  }

  @Test
  @DisplayName("PrepareAnvil clears result when enchanting forbidden tier")
  void testPrepareAnvilForbidden() {
    PrepareAnvilEvent event = mock(PrepareAnvilEvent.class);
    AnvilView view = mock(AnvilView.class);
    Player player = mock(Player.class);
    ItemStack result = mock(ItemStack.class);

    when(event.getView()).thenReturn(view);
    when(view.getPlayer()).thenReturn(player);
    when(event.getResult()).thenReturn(result);
    when(result.getAmount()).thenReturn(1);
    when(result.getType()).thenReturn(Material.DIAMOND_CHESTPLATE);

    Map<org.bukkit.enchantments.Enchantment, Integer> mockEnchants =
        java.util.Collections.singletonMap(null, 1);
    when(result.getEnchantments()).thenReturn(mockEnchants);

    TierKey key = TierKey.of(EquipmentCategory.ARMOR, "diamond");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isEnchantmentForbidden(key)).thenReturn(true);

    listener.onPrepareAnvil(event);

    verify(event).setResult(null);
    verify(feedback).notifyEnchantmentForbidden(player, key);
  }

  @Test
  @DisplayName("PrepareAnvil ignores non-player, empty, and unenchanted results")
  void testPrepareAnvilIgnoresNonPlayerEmptyAndUnenchanted() {
    PrepareAnvilEvent event = mock(PrepareAnvilEvent.class);
    AnvilView view = mock(AnvilView.class);
    HumanEntity viewer = mock(HumanEntity.class);
    Player player = mock(Player.class);
    ItemStack zeroAmount = mock(ItemStack.class);
    ItemStack unenchanted = mock(ItemStack.class);

    when(event.getView()).thenReturn(view);
    when(view.getPlayer()).thenReturn(viewer, player, player, player);
    when(event.getResult()).thenReturn(null, zeroAmount, unenchanted);
    when(zeroAmount.getAmount()).thenReturn(0);
    when(unenchanted.getAmount()).thenReturn(1);
    when(unenchanted.getType()).thenReturn(Material.DIAMOND_CHESTPLATE);
    when(unenchanted.getEnchantments()).thenReturn(Map.of());
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isEnchantmentForbidden(TierKey.of(EquipmentCategory.ARMOR, "diamond")))
        .thenReturn(true);

    listener.onPrepareAnvil(event);
    listener.onPrepareAnvil(event);
    listener.onPrepareAnvil(event);

    verify(event, never()).setResult(null);
    verify(feedback, never())
        .notifyEnchantmentForbidden(player, TierKey.of(EquipmentCategory.ARMOR, "diamond"));
  }

  @Test
  @DisplayName("PrepareAnvil returns immediately for a bypassed player")
  void testPrepareAnvilBypassed() {
    PrepareAnvilEvent event = mock(PrepareAnvilEvent.class);
    AnvilView view = mock(AnvilView.class);
    Player player = mock(Player.class);
    ItemStack result = mock(ItemStack.class);

    when(event.getView()).thenReturn(view);
    when(view.getPlayer()).thenReturn(player);
    when(feedback.canBypass(player)).thenReturn(true);
    when(event.getResult()).thenReturn(result);

    listener.onPrepareAnvil(event);

    verify(event, never()).setResult(null);
    verifyNoInteractions(queryService);
  }

  @Test
  @DisplayName("PrepareAnvil ignores a forbidden tier without enchantments")
  void testPrepareAnvilWithoutEnchantments() {
    PrepareAnvilEvent event = mock(PrepareAnvilEvent.class);
    AnvilView view = mock(AnvilView.class);
    Player player = mock(Player.class);
    ItemStack result = mock(ItemStack.class);
    TierKey key = TierKey.of(EquipmentCategory.ARMOR, "diamond");

    when(event.getView()).thenReturn(view);
    when(view.getPlayer()).thenReturn(player);
    when(event.getResult()).thenReturn(result);
    when(result.getAmount()).thenReturn(1);
    when(result.getType()).thenReturn(Material.DIAMOND_CHESTPLATE);
    when(result.getEnchantments()).thenReturn(Map.of());
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isEnchantmentForbidden(key)).thenReturn(true);

    listener.onPrepareAnvil(event);

    verify(event, never()).setResult(null);
    verify(feedback, never()).notifyEnchantmentForbidden(player, key);
  }

  @Test
  @DisplayName("PrepareSmithing clears result when carrying enchantments to forbidden tier")
  void testPrepareSmithingForbidden() {
    PrepareSmithingEvent event = mock(PrepareSmithingEvent.class);
    InventoryView view = mock(InventoryView.class);
    Player player = mock(Player.class);
    ItemStack result = mock(ItemStack.class);

    when(event.getView()).thenReturn(view);
    when(view.getPlayer()).thenReturn(player);
    when(event.getResult()).thenReturn(result);
    when(result.getAmount()).thenReturn(1);
    when(result.getType()).thenReturn(Material.NETHERITE_SWORD);

    Map<org.bukkit.enchantments.Enchantment, Integer> mockEnchants =
        java.util.Collections.singletonMap(null, 1);
    when(result.getEnchantments()).thenReturn(mockEnchants);

    TierKey key = TierKey.of(EquipmentCategory.WEAPONS, "netherite");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isEnchantmentForbidden(key)).thenReturn(true);

    listener.onPrepareSmithing(event);

    verify(event).setResult(null);
    verify(feedback).notifyEnchantmentForbidden(player, key);
  }

  @Test
  @DisplayName("PrepareSmithing ignores unenchanted and allowed results")
  void testPrepareSmithingUnenchantedAndAllowed() {
    PrepareSmithingEvent event = mock(PrepareSmithingEvent.class);
    InventoryView view = mock(InventoryView.class);
    Player player = mock(Player.class);
    ItemStack item = mock(ItemStack.class);
    TierKey key = TierKey.of(EquipmentCategory.WEAPONS, "diamond");

    when(event.getView()).thenReturn(view);
    when(view.getPlayer()).thenReturn(player);
    when(event.getResult()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);
    when(item.getType()).thenReturn(Material.DIAMOND_SWORD);
    when(item.getEnchantments()).thenReturn(Map.of());
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isEnchantmentForbidden(key)).thenReturn(false);

    listener.onPrepareSmithing(event);

    verify(event, never()).setResult(null);
  }

  @Test
  @DisplayName("PrepareSmithing returns immediately for a non-player viewer")
  void testPrepareSmithingNonPlayerViewer() {
    PrepareSmithingEvent event = mock(PrepareSmithingEvent.class);
    InventoryView view = mock(InventoryView.class);
    HumanEntity viewer = mock(HumanEntity.class);

    when(event.getView()).thenReturn(view);
    when(view.getPlayer()).thenReturn(viewer);

    listener.onPrepareSmithing(event);

    verifyNoInteractions(feedback, queryService);
  }

  @Test
  @DisplayName("PrepareSmithing ignores a forbidden tier without enchantments")
  void testPrepareSmithingWithoutEnchantments() {
    PrepareSmithingEvent event = mock(PrepareSmithingEvent.class);
    InventoryView view = mock(InventoryView.class);
    Player player = mock(Player.class);
    ItemStack result = mock(ItemStack.class);
    TierKey key = TierKey.of(EquipmentCategory.WEAPONS, "diamond");

    when(event.getView()).thenReturn(view);
    when(view.getPlayer()).thenReturn(player);
    when(event.getResult()).thenReturn(result);
    when(result.getAmount()).thenReturn(1);
    when(result.getType()).thenReturn(Material.DIAMOND_SWORD);
    when(result.getEnchantments()).thenReturn(Map.of());
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isEnchantmentForbidden(key)).thenReturn(true);

    listener.onPrepareSmithing(event);

    verify(event, never()).setResult(null);
    verify(feedback, never()).notifyEnchantmentForbidden(player, key);
  }

  @Test
  @DisplayName("EnchantItemEvent returns immediately for bypassed player")
  void testEnchantItemBypassed() {
    EnchantItemEvent event = mock(EnchantItemEvent.class);
    Player player = mock(Player.class);
    when(event.getEnchanter()).thenReturn(player);
    when(feedback.canBypass(player)).thenReturn(true);

    listener.onEnchantItem(event);

    verify(event, never()).setCancelled(true);
    verifyNoInteractions(queryService);
  }

  @Test
  @DisplayName("PrepareAnvil ignores unclassified and allowed results")
  void testPrepareAnvilUnclassifiedAndAllowed() {
    PrepareAnvilEvent event = mock(PrepareAnvilEvent.class);
    AnvilView view = mock(AnvilView.class);
    Player player = mock(Player.class);
    ItemStack stick = mock(ItemStack.class);
    ItemStack allowedItem = mock(ItemStack.class);

    when(event.getView()).thenReturn(view);
    when(view.getPlayer()).thenReturn(player);
    when(feedback.canBypass(player)).thenReturn(false);

    // Unclassified stick
    when(event.getResult()).thenReturn(stick);
    when(stick.getAmount()).thenReturn(1);
    when(stick.getType()).thenReturn(Material.STICK);
    listener.onPrepareAnvil(event);
    verify(event, never()).setResult(null);

    // Allowed tier item
    when(event.getResult()).thenReturn(allowedItem);
    when(allowedItem.getAmount()).thenReturn(1);
    when(allowedItem.getType()).thenReturn(Material.IRON_SWORD);
    when(queryService.isEnchantmentForbidden(TierKey.of(EquipmentCategory.WEAPONS, "iron")))
        .thenReturn(false);
    listener.onPrepareAnvil(event);
    verify(event, never()).setResult(null);
  }

  @Test
  @DisplayName("PrepareSmithing handles bypassed, null/empty results, and unclassified items")
  void testPrepareSmithingEdgeCases() {
    PrepareSmithingEvent event = mock(PrepareSmithingEvent.class);
    InventoryView view = mock(InventoryView.class);
    Player player = mock(Player.class);

    when(event.getView()).thenReturn(view);
    when(view.getPlayer()).thenReturn(player);

    // Bypassed
    when(feedback.canBypass(player)).thenReturn(true);
    listener.onPrepareSmithing(event);

    // Not bypassed, null result
    when(feedback.canBypass(player)).thenReturn(false);
    when(event.getResult()).thenReturn(null);
    listener.onPrepareSmithing(event);

    // Amount <= 0
    ItemStack zeroItem = mock(ItemStack.class);
    when(zeroItem.getAmount()).thenReturn(0);
    when(event.getResult()).thenReturn(zeroItem);
    listener.onPrepareSmithing(event);

    // Unclassified item
    ItemStack stick = mock(ItemStack.class);
    when(stick.getAmount()).thenReturn(1);
    when(stick.getType()).thenReturn(Material.STICK);
    when(event.getResult()).thenReturn(stick);
    listener.onPrepareSmithing(event);

    verify(event, never()).setResult(null);
  }

  @Test
  @DisplayName("Constructor rejects null arguments")
  void testConstructorNullChecks() {
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> new EnchantmentRestrictionListener(null, feedback));
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> new EnchantmentRestrictionListener(queryService, null));
  }
}
