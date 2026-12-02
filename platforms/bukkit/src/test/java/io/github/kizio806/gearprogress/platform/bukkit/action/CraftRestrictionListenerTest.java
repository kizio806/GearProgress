package io.github.kizio806.gearprogress.platform.bukkit.action;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import io.github.kizio806.gearprogress.application.service.RestrictionQueryService;
import io.github.kizio806.gearprogress.core.model.category.EquipmentCategory;
import io.github.kizio806.gearprogress.core.model.rule.RestrictionType;
import io.github.kizio806.gearprogress.core.model.tier.TierKey;
import io.github.kizio806.gearprogress.platform.bukkit.testutil.MockBukkitSetup;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.inventory.CraftingInventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("CraftRestrictionListener Unit Tests")
class CraftRestrictionListenerTest {

  @BeforeAll
  static void beforeAll() {
    MockBukkitSetup.ensureInitialized();
  }

  private RestrictionQueryService queryService;
  private FeedbackNotifier feedback;
  private CraftRestrictionListener listener;

  @BeforeEach
  void setUp() {
    queryService = mock(RestrictionQueryService.class);
    feedback = mock(FeedbackNotifier.class);
    listener = new CraftRestrictionListener(queryService, feedback);
  }

  @Test
  @DisplayName("PrepareCraft cancels result when tier craft is restricted")
  void testPrepareCraftRestricted() {
    PrepareItemCraftEvent event = mock(PrepareItemCraftEvent.class);
    CraftingInventory inv = mock(CraftingInventory.class);
    InventoryView view = mock(InventoryView.class);
    Player player = mock(Player.class);
    ItemStack item = mock(ItemStack.class);

    when(event.getInventory()).thenReturn(inv);
    when(event.getView()).thenReturn(view);
    when(view.getPlayer()).thenReturn(player);
    when(inv.getResult()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);
    when(item.getType()).thenReturn(Material.DIAMOND_SWORD);

    TierKey key = TierKey.of(EquipmentCategory.WEAPONS, "diamond");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(key, RestrictionType.CRAFT)).thenReturn(true);

    listener.onPrepareCraft(event);

    verify(inv).setResult(null);
  }

  @Test
  @DisplayName("PrepareCraft does not clear result when bypassed")
  void testPrepareCraftBypassed() {
    PrepareItemCraftEvent event = mock(PrepareItemCraftEvent.class);
    CraftingInventory inv = mock(CraftingInventory.class);
    InventoryView view = mock(InventoryView.class);
    Player player = mock(Player.class);
    ItemStack item = mock(ItemStack.class);

    when(event.getInventory()).thenReturn(inv);
    when(event.getView()).thenReturn(view);
    when(view.getPlayer()).thenReturn(player);
    when(inv.getResult()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);
    when(feedback.canBypass(player)).thenReturn(true);

    listener.onPrepareCraft(event);

    verify(inv, never()).setResult(null);
  }

  @Test
  @DisplayName("PrepareCraft ignores empty, zero, and unclassified results")
  void testPrepareCraftIgnoresInvalidResults() {
    PrepareItemCraftEvent event = mock(PrepareItemCraftEvent.class);
    CraftingInventory inv = mock(CraftingInventory.class);
    InventoryView view = mock(InventoryView.class);
    Player player = mock(Player.class);
    ItemStack zeroAmount = mock(ItemStack.class);
    ItemStack unknownItem = mock(ItemStack.class);

    when(event.getInventory()).thenReturn(inv);
    when(event.getView()).thenReturn(view);
    when(view.getPlayer()).thenReturn(player);
    when(inv.getResult()).thenReturn(null, zeroAmount, unknownItem);
    when(zeroAmount.getAmount()).thenReturn(0);
    when(unknownItem.getAmount()).thenReturn(1);
    when(unknownItem.getType()).thenReturn(Material.STICK);
    when(feedback.canBypass(player)).thenReturn(false);

    listener.onPrepareCraft(event);
    listener.onPrepareCraft(event);
    listener.onPrepareCraft(event);

    verify(inv, never()).setResult(null);
    verifyNoInteractions(queryService);
  }

  @Test
  @DisplayName("PrepareCraft leaves unrestricted result unchanged")
  void testPrepareCraftUnrestricted() {
    PrepareItemCraftEvent event = mock(PrepareItemCraftEvent.class);
    CraftingInventory inv = mock(CraftingInventory.class);
    InventoryView view = mock(InventoryView.class);
    Player player = mock(Player.class);
    ItemStack item = mock(ItemStack.class);

    when(event.getInventory()).thenReturn(inv);
    when(event.getView()).thenReturn(view);
    when(view.getPlayer()).thenReturn(player);
    when(inv.getResult()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);
    when(item.getType()).thenReturn(Material.DIAMOND_SWORD);
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(
            TierKey.of(EquipmentCategory.WEAPONS, "diamond"), RestrictionType.CRAFT))
        .thenReturn(false);

    listener.onPrepareCraft(event);

    verify(inv, never()).setResult(null);
  }

  @Test
  @DisplayName("PrepareCraft handles a non-player viewer")
  void testPrepareCraftNonPlayerViewer() {
    PrepareItemCraftEvent event = mock(PrepareItemCraftEvent.class);
    CraftingInventory inv = mock(CraftingInventory.class);
    InventoryView view = mock(InventoryView.class);
    HumanEntity viewer = mock(HumanEntity.class);
    ItemStack item = mock(ItemStack.class);

    when(event.getInventory()).thenReturn(inv);
    when(event.getView()).thenReturn(view);
    when(view.getPlayer()).thenReturn(viewer);
    when(inv.getResult()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);
    when(item.getType()).thenReturn(Material.STICK);

    listener.onPrepareCraft(event);

    verify(inv, never()).setResult(null);
    verifyNoInteractions(feedback, queryService);
  }

  @Test
  @DisplayName("CraftItemEvent is cancelled and notifies player when restricted")
  void testCraftItemEventRestricted() {
    CraftItemEvent event = mock(CraftItemEvent.class);
    Player player = mock(Player.class);
    ItemStack item = mock(ItemStack.class);

    when(event.getWhoClicked()).thenReturn(player);
    when(event.getCurrentItem()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);
    when(item.getType()).thenReturn(Material.DIAMOND_CHESTPLATE);

    TierKey key = TierKey.of(EquipmentCategory.ARMOR, "diamond");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(key, RestrictionType.CRAFT)).thenReturn(true);

    listener.onCraft(event);

    verify(event).setCancelled(true);
    verify(feedback).notifyRestricted(player, key, RestrictionType.CRAFT);
  }

  @Test
  @DisplayName("CraftItemEvent ignores invalid results and non-player clicks")
  void testCraftItemEventIgnoresInvalidResultsAndNonPlayer() {
    CraftItemEvent event = mock(CraftItemEvent.class);
    HumanEntity viewer = mock(HumanEntity.class);
    ItemStack zeroAmount = mock(ItemStack.class);

    when(event.getWhoClicked()).thenReturn(viewer);
    when(event.getCurrentItem()).thenReturn(null, zeroAmount);
    when(zeroAmount.getAmount()).thenReturn(0);

    listener.onCraft(event);
    listener.onCraft(event);

    verify(event, never()).setCancelled(true);
    verifyNoInteractions(queryService, feedback);
  }

  @Test
  @DisplayName("CraftItemEvent leaves unrestricted item allowed")
  void testCraftItemEventUnrestricted() {
    CraftItemEvent event = mock(CraftItemEvent.class);
    Player player = mock(Player.class);
    ItemStack item = mock(ItemStack.class);
    TierKey key = TierKey.of(EquipmentCategory.WEAPONS, "diamond");

    when(event.getWhoClicked()).thenReturn(player);
    when(event.getCurrentItem()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);
    when(item.getType()).thenReturn(Material.DIAMOND_SWORD);
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(key, RestrictionType.CRAFT)).thenReturn(false);

    listener.onCraft(event);

    verify(event, never()).setCancelled(true);
    verify(feedback, never()).notifyRestricted(player, key, RestrictionType.CRAFT);
  }

  @Test
  @DisplayName("CraftItemEvent returns immediately for bypassed player")
  void testCraftItemEventBypassed() {
    CraftItemEvent event = mock(CraftItemEvent.class);
    Player player = mock(Player.class);
    ItemStack item = mock(ItemStack.class);

    when(event.getWhoClicked()).thenReturn(player);
    when(event.getCurrentItem()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);
    when(feedback.canBypass(player)).thenReturn(true);

    listener.onCraft(event);

    verify(event, never()).setCancelled(true);
    verifyNoInteractions(queryService);
  }

  @Test
  @DisplayName("PrepareSmithing clears result when tier craft is restricted")
  void testPrepareSmithingRestricted() {
    PrepareSmithingEvent event = mock(PrepareSmithingEvent.class);
    InventoryView view = mock(InventoryView.class);
    Player player = mock(Player.class);
    ItemStack item = mock(ItemStack.class);

    when(event.getView()).thenReturn(view);
    when(view.getPlayer()).thenReturn(player);
    when(event.getResult()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);
    when(item.getType()).thenReturn(Material.NETHERITE_CHESTPLATE);

    TierKey key = TierKey.of(EquipmentCategory.ARMOR, "netherite");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(key, RestrictionType.CRAFT)).thenReturn(true);

    listener.onPrepareSmithing(event);

    verify(event).setResult(null);
  }

  @Test
  @DisplayName("PrepareSmithing ignores invalid and unrestricted results")
  void testPrepareSmithingIgnoresInvalidAndUnrestrictedResults() {
    PrepareSmithingEvent event = mock(PrepareSmithingEvent.class);
    InventoryView view = mock(InventoryView.class);
    Player player = mock(Player.class);
    ItemStack zeroAmount = mock(ItemStack.class);
    ItemStack item = mock(ItemStack.class);

    when(event.getView()).thenReturn(view);
    when(view.getPlayer()).thenReturn(player);
    when(event.getResult()).thenReturn(null, zeroAmount, item);
    when(zeroAmount.getAmount()).thenReturn(0);
    when(item.getAmount()).thenReturn(1);
    when(item.getType()).thenReturn(Material.DIAMOND_SWORD);
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(
            TierKey.of(EquipmentCategory.WEAPONS, "diamond"), RestrictionType.CRAFT))
        .thenReturn(false);

    listener.onPrepareSmithing(event);
    listener.onPrepareSmithing(event);
    listener.onPrepareSmithing(event);

    verify(event, never()).setResult(null);
  }

  @Test
  @DisplayName("PrepareSmithing handles a non-player viewer")
  void testPrepareSmithingNonPlayerViewer() {
    PrepareSmithingEvent event = mock(PrepareSmithingEvent.class);
    InventoryView view = mock(InventoryView.class);
    HumanEntity viewer = mock(HumanEntity.class);
    ItemStack item = mock(ItemStack.class);

    when(event.getView()).thenReturn(view);
    when(view.getPlayer()).thenReturn(viewer);
    when(event.getResult()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);

    listener.onPrepareSmithing(event);

    verify(event, never()).setResult(null);
    verifyNoInteractions(feedback, queryService);
  }

  @Test
  @DisplayName("PrepareSmithing returns immediately for bypassed player")
  void testPrepareSmithingBypassed() {
    PrepareSmithingEvent event = mock(PrepareSmithingEvent.class);
    InventoryView view = mock(InventoryView.class);
    Player player = mock(Player.class);
    ItemStack item = mock(ItemStack.class);

    when(event.getView()).thenReturn(view);
    when(view.getPlayer()).thenReturn(player);
    when(event.getResult()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);
    when(feedback.canBypass(player)).thenReturn(true);

    listener.onPrepareSmithing(event);

    verify(event, never()).setResult(null);
    verifyNoInteractions(queryService);
  }

  @Test
  @DisplayName("CraftItemEvent ignores non-player whoClicked with valid item")
  void testCraftItemEventNonPlayerClicker() {
    CraftItemEvent event = mock(CraftItemEvent.class);
    HumanEntity viewer = mock(HumanEntity.class);
    ItemStack item = mock(ItemStack.class);

    when(event.getWhoClicked()).thenReturn(viewer);
    when(event.getCurrentItem()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);

    listener.onCraft(event);

    verify(event, never()).setCancelled(true);
    verifyNoInteractions(feedback, queryService);
  }

  @Test
  @DisplayName("CraftItemEvent allows unclassified item")
  void testCraftItemEventUnclassified() {
    CraftItemEvent event = mock(CraftItemEvent.class);
    Player player = mock(Player.class);
    ItemStack item = mock(ItemStack.class);

    when(event.getWhoClicked()).thenReturn(player);
    when(event.getCurrentItem()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);
    when(item.getType()).thenReturn(Material.DIRT);
    when(feedback.canBypass(player)).thenReturn(false);

    listener.onCraft(event);

    verify(event, never()).setCancelled(true);
    verifyNoInteractions(queryService);
  }

  @Test
  @DisplayName("Constructor rejects null arguments")
  void testConstructorNullChecks() {
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> new CraftRestrictionListener(null, feedback));
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> new CraftRestrictionListener(queryService, null));
  }
}
