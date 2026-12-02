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
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("InventoryMoveRestrictionListener Unit Tests")
class InventoryMoveRestrictionListenerTest {

  @BeforeAll
  static void beforeAll() {
    MockBukkitSetup.ensureInitialized();
  }

  private RestrictionQueryService queryService;
  private FeedbackNotifier feedback;
  private InventoryMoveRestrictionListener listener;

  @BeforeEach
  void setUp() {
    queryService = mock(RestrictionQueryService.class);
    feedback = mock(FeedbackNotifier.class);
    listener = new InventoryMoveRestrictionListener(queryService, feedback);
  }

  @Test
  @DisplayName("Inventory click is cancelled when moving restricted item")
  void testInventoryClickRestricted() {
    InventoryClickEvent event = mock(InventoryClickEvent.class);
    Player player = mock(Player.class);
    ItemStack current = mock(ItemStack.class);

    when(event.getWhoClicked()).thenReturn(player);
    when(event.getCurrentItem()).thenReturn(current);
    when(current.getAmount()).thenReturn(1);
    when(current.getType()).thenReturn(Material.NETHERITE_CHESTPLATE);

    TierKey key = TierKey.of(EquipmentCategory.ARMOR, "netherite");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(key, RestrictionType.INVENTORY_MOVE)).thenReturn(true);

    listener.onInventoryClick(event);

    verify(event).setCancelled(true);
    verify(feedback).notifyRestricted(player, key, RestrictionType.INVENTORY_MOVE);
  }

  @Test
  @DisplayName("Inventory drag is cancelled when moving restricted item")
  void testInventoryDragRestricted() {
    InventoryDragEvent event = mock(InventoryDragEvent.class);
    Player player = mock(Player.class);
    ItemStack cursor = mock(ItemStack.class);

    when(event.getWhoClicked()).thenReturn(player);
    when(event.getOldCursor()).thenReturn(cursor);
    when(cursor.getAmount()).thenReturn(1);
    when(cursor.getType()).thenReturn(Material.NETHERITE_PICKAXE);

    TierKey key = TierKey.of(EquipmentCategory.TOOLS, "netherite");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(key, RestrictionType.INVENTORY_MOVE)).thenReturn(true);

    listener.onInventoryDrag(event);

    verify(event).setCancelled(true);
    verify(feedback).notifyRestricted(player, key, RestrictionType.INVENTORY_MOVE);
  }

  @Test
  @DisplayName("Player drop item is cancelled when INVENTORY_MOVE is restricted")
  void testDropItemRestricted() {
    PlayerDropItemEvent event = mock(PlayerDropItemEvent.class);
    Player player = mock(Player.class);
    Item itemEntity = mock(Item.class);
    ItemStack item = mock(ItemStack.class);

    when(event.getPlayer()).thenReturn(player);
    when(event.getItemDrop()).thenReturn(itemEntity);
    when(itemEntity.getItemStack()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);
    when(item.getType()).thenReturn(Material.NETHERITE_SWORD);

    TierKey key = TierKey.of(EquipmentCategory.WEAPONS, "netherite");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(key, RestrictionType.INVENTORY_MOVE)).thenReturn(true);

    listener.onPlayerDropItem(event);

    verify(event).setCancelled(true);
    verify(feedback).notifyRestricted(player, key, RestrictionType.INVENTORY_MOVE);
  }

  @Test
  @DisplayName("Player swap hands is cancelled when INVENTORY_MOVE is restricted")
  void testSwapHandsRestricted() {
    PlayerSwapHandItemsEvent event = mock(PlayerSwapHandItemsEvent.class);
    Player player = mock(Player.class);
    ItemStack mainHand = mock(ItemStack.class);

    when(event.getPlayer()).thenReturn(player);
    when(event.getMainHandItem()).thenReturn(mainHand);
    when(mainHand.getAmount()).thenReturn(1);
    when(mainHand.getType()).thenReturn(Material.NETHERITE_AXE);

    TierKey key = TierKey.of(EquipmentCategory.TOOLS, "netherite");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(key, RestrictionType.INVENTORY_MOVE)).thenReturn(true);

    listener.onPlayerSwapHandItems(event);

    verify(event).setCancelled(true);
    verify(feedback).notifyRestricted(player, key, RestrictionType.INVENTORY_MOVE);
  }

  @Test
  @DisplayName("Inventory click ignores non-player clicker or bypass")
  void testInventoryClickBypassAndNonPlayer() {
    InventoryClickEvent nonPlayerEvent = mock(InventoryClickEvent.class);
    when(nonPlayerEvent.getWhoClicked()).thenReturn(mock(org.bukkit.entity.HumanEntity.class));
    listener.onInventoryClick(nonPlayerEvent);
    verify(nonPlayerEvent, org.mockito.Mockito.never()).setCancelled(true);

    InventoryClickEvent bypassEvent = mock(InventoryClickEvent.class);
    Player player = mock(Player.class);
    when(bypassEvent.getWhoClicked()).thenReturn(player);
    when(feedback.canBypass(player)).thenReturn(true);
    listener.onInventoryClick(bypassEvent);
    verify(bypassEvent, org.mockito.Mockito.never()).setCancelled(true);
  }

  @Test
  @DisplayName("Inventory click cancels when cursor item is restricted")
  void testInventoryClickCursorRestricted() {
    InventoryClickEvent event = mock(InventoryClickEvent.class);
    Player player = mock(Player.class);
    ItemStack cursor = mock(ItemStack.class);

    when(event.getWhoClicked()).thenReturn(player);
    when(event.getCurrentItem()).thenReturn(null);
    when(event.getCursor()).thenReturn(cursor);
    when(cursor.getAmount()).thenReturn(1);
    when(cursor.getType()).thenReturn(Material.NETHERITE_HELMET);

    TierKey key = TierKey.of(EquipmentCategory.ARMOR, "netherite");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(key, RestrictionType.INVENTORY_MOVE)).thenReturn(true);

    listener.onInventoryClick(event);

    verify(event).setCancelled(true);
    verify(feedback).notifyRestricted(player, key, RestrictionType.INVENTORY_MOVE);
  }

  @Test
  @DisplayName("Inventory click cancels when number key swap target is restricted")
  void testInventoryClickNumberKeySwapRestricted() {
    InventoryClickEvent event = mock(InventoryClickEvent.class);
    Player player = mock(Player.class);
    org.bukkit.inventory.PlayerInventory inv = mock(org.bukkit.inventory.PlayerInventory.class);
    ItemStack hotbarItem = mock(ItemStack.class);

    when(event.getWhoClicked()).thenReturn(player);
    when(player.getInventory()).thenReturn(inv);
    when(event.getCurrentItem()).thenReturn(null);
    when(event.getCursor()).thenReturn(null);
    when(event.getClick()).thenReturn(org.bukkit.event.inventory.ClickType.NUMBER_KEY);
    when(event.getHotbarButton()).thenReturn(2);
    when(inv.getItem(2)).thenReturn(hotbarItem);
    when(hotbarItem.getAmount()).thenReturn(1);
    when(hotbarItem.getType()).thenReturn(Material.NETHERITE_BOOTS);

    TierKey key = TierKey.of(EquipmentCategory.ARMOR, "netherite");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(key, RestrictionType.INVENTORY_MOVE)).thenReturn(true);

    listener.onInventoryClick(event);

    verify(event).setCancelled(true);
    verify(feedback).notifyRestricted(player, key, RestrictionType.INVENTORY_MOVE);
  }

  @Test
  @DisplayName("Player swap hands cancels when offhand item is restricted")
  void testSwapHandsOffHandRestricted() {
    PlayerSwapHandItemsEvent event = mock(PlayerSwapHandItemsEvent.class);
    Player player = mock(Player.class);
    ItemStack mainHand = mock(ItemStack.class);
    ItemStack offHand = mock(ItemStack.class);

    when(event.getPlayer()).thenReturn(player);
    when(event.getMainHandItem()).thenReturn(mainHand);
    when(mainHand.getAmount()).thenReturn(1);
    when(mainHand.getType()).thenReturn(Material.DIRT);

    when(event.getOffHandItem()).thenReturn(offHand);
    when(offHand.getAmount()).thenReturn(1);
    when(offHand.getType()).thenReturn(Material.NETHERITE_SWORD);

    TierKey key = TierKey.of(EquipmentCategory.WEAPONS, "netherite");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(key, RestrictionType.INVENTORY_MOVE)).thenReturn(true);

    listener.onPlayerSwapHandItems(event);

    verify(event).setCancelled(true);
    verify(feedback).notifyRestricted(player, key, RestrictionType.INVENTORY_MOVE);
  }

  @Test
  @DisplayName("Inventory click leaves allowed current, cursor, and hotbar items unchanged")
  void testInventoryClickAllowedItems() {
    InventoryClickEvent event = mock(InventoryClickEvent.class);
    Player player = mock(Player.class);
    ItemStack current = mock(ItemStack.class);
    ItemStack cursor = mock(ItemStack.class);
    org.bukkit.inventory.PlayerInventory inventory =
        mock(org.bukkit.inventory.PlayerInventory.class);

    when(event.getWhoClicked()).thenReturn(player);
    when(feedback.canBypass(player)).thenReturn(false);
    when(event.getCurrentItem()).thenReturn(current);
    when(current.getAmount()).thenReturn(1);
    when(current.getType()).thenReturn(Material.DIRT);
    when(event.getCursor()).thenReturn(cursor);
    when(cursor.getAmount()).thenReturn(1);
    when(cursor.getType()).thenReturn(Material.STICK);
    when(event.getClick()).thenReturn(org.bukkit.event.inventory.ClickType.NUMBER_KEY);
    when(event.getHotbarButton()).thenReturn(-1, 2);
    when(player.getInventory()).thenReturn(inventory);
    when(inventory.getItem(2)).thenReturn(null);

    listener.onInventoryClick(event);
    listener.onInventoryClick(event);

    verify(event, never()).setCancelled(true);
  }

  @Test
  @DisplayName("Inventory drag ignores non-player, bypass, empty, and allowed cursor")
  void testInventoryDragAllowedCases() {
    InventoryDragEvent nonPlayerEvent = mock(InventoryDragEvent.class);
    when(nonPlayerEvent.getWhoClicked()).thenReturn(mock(org.bukkit.entity.HumanEntity.class));
    listener.onInventoryDrag(nonPlayerEvent);
    verifyNoInteractions(feedback, queryService);

    InventoryDragEvent bypassEvent = mock(InventoryDragEvent.class);
    Player bypassed = mock(Player.class);
    when(bypassEvent.getWhoClicked()).thenReturn(bypassed);
    when(feedback.canBypass(bypassed)).thenReturn(true);
    listener.onInventoryDrag(bypassEvent);
    verify(bypassEvent, never()).setCancelled(true);

    InventoryDragEvent allowedEvent = mock(InventoryDragEvent.class);
    Player player = mock(Player.class);
    ItemStack cursor = mock(ItemStack.class);
    when(allowedEvent.getWhoClicked()).thenReturn(player);
    when(feedback.canBypass(player)).thenReturn(false);
    when(allowedEvent.getOldCursor()).thenReturn(null, cursor);
    when(cursor.getAmount()).thenReturn(1);
    when(cursor.getType()).thenReturn(Material.STICK);
    listener.onInventoryDrag(allowedEvent);
    listener.onInventoryDrag(allowedEvent);

    verify(allowedEvent, never()).setCancelled(true);
  }

  @Test
  @DisplayName("Drop item ignores bypass and allowed item")
  void testDropItemAllowedCases() {
    PlayerDropItemEvent bypassEvent = mock(PlayerDropItemEvent.class);
    Player bypassed = mock(Player.class);
    when(bypassEvent.getPlayer()).thenReturn(bypassed);
    when(feedback.canBypass(bypassed)).thenReturn(true);
    listener.onPlayerDropItem(bypassEvent);
    verify(bypassEvent, never()).setCancelled(true);

    PlayerDropItemEvent allowedEvent = mock(PlayerDropItemEvent.class);
    Player player = mock(Player.class);
    Item itemEntity = mock(Item.class);
    ItemStack item = mock(ItemStack.class);
    when(allowedEvent.getPlayer()).thenReturn(player);
    when(allowedEvent.getItemDrop()).thenReturn(itemEntity);
    when(itemEntity.getItemStack()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);
    when(item.getType()).thenReturn(Material.DIAMOND_SWORD);
    when(feedback.canBypass(player)).thenReturn(false);
    listener.onPlayerDropItem(allowedEvent);

    verify(allowedEvent, never()).setCancelled(true);
  }

  @Test
  @DisplayName("Swap hands ignores bypass, empty, and allowed items")
  void testSwapHandsAllowedCases() {
    PlayerSwapHandItemsEvent bypassEvent = mock(PlayerSwapHandItemsEvent.class);
    Player bypassed = mock(Player.class);
    when(bypassEvent.getPlayer()).thenReturn(bypassed);
    when(feedback.canBypass(bypassed)).thenReturn(true);
    listener.onPlayerSwapHandItems(bypassEvent);
    verify(bypassEvent, never()).setCancelled(true);

    PlayerSwapHandItemsEvent allowedEvent = mock(PlayerSwapHandItemsEvent.class);
    Player player = mock(Player.class);
    ItemStack main = mock(ItemStack.class);
    ItemStack off = mock(ItemStack.class);
    when(allowedEvent.getPlayer()).thenReturn(player);
    when(feedback.canBypass(player)).thenReturn(false);
    when(allowedEvent.getMainHandItem()).thenReturn(null, main);
    when(allowedEvent.getOffHandItem()).thenReturn(off);
    when(main.getAmount()).thenReturn(1);
    when(main.getType()).thenReturn(Material.DIAMOND_SWORD);
    when(off.getAmount()).thenReturn(1);
    when(off.getType()).thenReturn(Material.STICK);
    listener.onPlayerSwapHandItems(allowedEvent);
    listener.onPlayerSwapHandItems(allowedEvent);

    verify(allowedEvent, never()).setCancelled(true);
  }

  @Test
  @DisplayName("InventoryClick handles amount <= 0 and allowed classified items")
  void testInventoryClickZeroAmountAndAllowedClassified() {
    Player player = mock(Player.class);
    when(feedback.canBypass(player)).thenReturn(false);

    // current item amount <= 0
    InventoryClickEvent zeroCurrentEvent = mock(InventoryClickEvent.class);
    ItemStack zeroCurrent = mock(ItemStack.class);
    when(zeroCurrentEvent.getWhoClicked()).thenReturn(player);
    when(zeroCurrentEvent.getCurrentItem()).thenReturn(zeroCurrent);
    when(zeroCurrent.getAmount()).thenReturn(0);
    listener.onInventoryClick(zeroCurrentEvent);
    verify(zeroCurrentEvent, never()).setCancelled(true);

    // current item classified but allowed
    InventoryClickEvent allowedCurrentEvent = mock(InventoryClickEvent.class);
    ItemStack ironSword = mock(ItemStack.class);
    TierKey ironKey = TierKey.of(EquipmentCategory.WEAPONS, "iron");
    when(allowedCurrentEvent.getWhoClicked()).thenReturn(player);
    when(allowedCurrentEvent.getCurrentItem()).thenReturn(ironSword);
    when(ironSword.getAmount()).thenReturn(1);
    when(ironSword.getType()).thenReturn(Material.IRON_SWORD);
    when(queryService.isActionRestricted(ironKey, RestrictionType.INVENTORY_MOVE))
        .thenReturn(false);
    listener.onInventoryClick(allowedCurrentEvent);
    verify(allowedCurrentEvent, never()).setCancelled(true);

    // cursor item amount <= 0
    InventoryClickEvent zeroCursorEvent = mock(InventoryClickEvent.class);
    ItemStack zeroCursor = mock(ItemStack.class);
    when(zeroCursorEvent.getWhoClicked()).thenReturn(player);
    when(zeroCursorEvent.getCurrentItem()).thenReturn(null);
    when(zeroCursorEvent.getCursor()).thenReturn(zeroCursor);
    when(zeroCursor.getAmount()).thenReturn(0);
    listener.onInventoryClick(zeroCursorEvent);
    verify(zeroCursorEvent, never()).setCancelled(true);

    // cursor item classified but allowed
    InventoryClickEvent allowedCursorEvent = mock(InventoryClickEvent.class);
    when(allowedCursorEvent.getWhoClicked()).thenReturn(player);
    when(allowedCursorEvent.getCurrentItem()).thenReturn(null);
    when(allowedCursorEvent.getCursor()).thenReturn(ironSword);
    listener.onInventoryClick(allowedCursorEvent);
    verify(allowedCursorEvent, never()).setCancelled(true);

    // hotbar item amount <= 0
    InventoryClickEvent zeroHotbarEvent = mock(InventoryClickEvent.class);
    org.bukkit.inventory.PlayerInventory inv = mock(org.bukkit.inventory.PlayerInventory.class);
    when(zeroHotbarEvent.getWhoClicked()).thenReturn(player);
    when(zeroHotbarEvent.getClick()).thenReturn(ClickType.NUMBER_KEY);
    when(zeroHotbarEvent.getHotbarButton()).thenReturn(1);
    when(player.getInventory()).thenReturn(inv);
    when(inv.getItem(1)).thenReturn(zeroCurrent);
    listener.onInventoryClick(zeroHotbarEvent);
    verify(zeroHotbarEvent, never()).setCancelled(true);

    // hotbar item classified but allowed
    InventoryClickEvent allowedHotbarEvent = mock(InventoryClickEvent.class);
    when(allowedHotbarEvent.getWhoClicked()).thenReturn(player);
    when(allowedHotbarEvent.getClick()).thenReturn(ClickType.NUMBER_KEY);
    when(allowedHotbarEvent.getHotbarButton()).thenReturn(1);
    when(inv.getItem(1)).thenReturn(ironSword);
    listener.onInventoryClick(allowedHotbarEvent);
    verify(allowedHotbarEvent, never()).setCancelled(true);

    // hotbar item unclassified (stick)
    InventoryClickEvent stickHotbarEvent = mock(InventoryClickEvent.class);
    ItemStack stick = mock(ItemStack.class);
    when(stick.getAmount()).thenReturn(1);
    when(stick.getType()).thenReturn(Material.STICK);
    when(stickHotbarEvent.getWhoClicked()).thenReturn(player);
    when(stickHotbarEvent.getClick()).thenReturn(ClickType.NUMBER_KEY);
    when(stickHotbarEvent.getHotbarButton()).thenReturn(1);
    when(inv.getItem(1)).thenReturn(stick);
    listener.onInventoryClick(stickHotbarEvent);
    verify(stickHotbarEvent, never()).setCancelled(true);
  }

  @Test
  @DisplayName("InventoryDrag handles zero amount and allowed classified cursor")
  void testInventoryDragZeroAmountAndAllowedClassified() {
    Player player = mock(Player.class);
    when(feedback.canBypass(player)).thenReturn(false);

    // cursor amount <= 0
    InventoryDragEvent zeroDrag = mock(InventoryDragEvent.class);
    ItemStack zeroCursor = mock(ItemStack.class);
    when(zeroDrag.getWhoClicked()).thenReturn(player);
    when(zeroDrag.getOldCursor()).thenReturn(zeroCursor);
    when(zeroCursor.getAmount()).thenReturn(0);
    listener.onInventoryDrag(zeroDrag);
    verify(zeroDrag, never()).setCancelled(true);

    // cursor classified but allowed
    InventoryDragEvent allowedDrag = mock(InventoryDragEvent.class);
    ItemStack ironSword = mock(ItemStack.class);
    TierKey ironKey = TierKey.of(EquipmentCategory.WEAPONS, "iron");
    when(allowedDrag.getWhoClicked()).thenReturn(player);
    when(allowedDrag.getOldCursor()).thenReturn(ironSword);
    when(ironSword.getAmount()).thenReturn(1);
    when(ironSword.getType()).thenReturn(Material.IRON_SWORD);
    when(queryService.isActionRestricted(ironKey, RestrictionType.INVENTORY_MOVE))
        .thenReturn(false);
    listener.onInventoryDrag(allowedDrag);
    verify(allowedDrag, never()).setCancelled(true);
  }

  @Test
  @DisplayName("PlayerDropItem handles unclassified and allowed items")
  void testPlayerDropItemUnclassifiedAndAllowed() {
    Player player = mock(Player.class);
    when(feedback.canBypass(player)).thenReturn(false);

    // unclassified stick
    PlayerDropItemEvent stickDrop = mock(PlayerDropItemEvent.class);
    Item stickEntity = mock(Item.class);
    ItemStack stick = mock(ItemStack.class);
    when(stickDrop.getPlayer()).thenReturn(player);
    when(stickDrop.getItemDrop()).thenReturn(stickEntity);
    when(stickEntity.getItemStack()).thenReturn(stick);
    when(stick.getAmount()).thenReturn(1);
    when(stick.getType()).thenReturn(Material.STICK);
    listener.onPlayerDropItem(stickDrop);
    verify(stickDrop, never()).setCancelled(true);

    // classified iron sword allowed
    PlayerDropItemEvent swordDrop = mock(PlayerDropItemEvent.class);
    Item swordEntity = mock(Item.class);
    ItemStack ironSword = mock(ItemStack.class);
    TierKey ironKey = TierKey.of(EquipmentCategory.WEAPONS, "iron");
    when(swordDrop.getPlayer()).thenReturn(player);
    when(swordDrop.getItemDrop()).thenReturn(swordEntity);
    when(swordEntity.getItemStack()).thenReturn(ironSword);
    when(ironSword.getAmount()).thenReturn(1);
    when(ironSword.getType()).thenReturn(Material.IRON_SWORD);
    when(queryService.isActionRestricted(ironKey, RestrictionType.INVENTORY_MOVE))
        .thenReturn(false);
    listener.onPlayerDropItem(swordDrop);
    verify(swordDrop, never()).setCancelled(true);
  }

  @Test
  @DisplayName(
      "PlayerSwapHandItems handles main/offhand zero amount, null offhand, and allowed items")
  void testPlayerSwapHandItemsEdgeBranches() {
    Player player = mock(Player.class);
    when(feedback.canBypass(player)).thenReturn(false);

    // main hand amount <= 0, offhand null
    PlayerSwapHandItemsEvent event1 = mock(PlayerSwapHandItemsEvent.class);
    ItemStack zeroItem = mock(ItemStack.class);
    when(event1.getPlayer()).thenReturn(player);
    when(event1.getMainHandItem()).thenReturn(zeroItem);
    when(zeroItem.getAmount()).thenReturn(0);
    when(event1.getOffHandItem()).thenReturn(null);
    listener.onPlayerSwapHandItems(event1);
    verify(event1, never()).setCancelled(true);

    // main hand unclassified, offhand amount <= 0
    PlayerSwapHandItemsEvent event2 = mock(PlayerSwapHandItemsEvent.class);
    ItemStack stick = mock(ItemStack.class);
    when(event2.getPlayer()).thenReturn(player);
    when(event2.getMainHandItem()).thenReturn(stick);
    when(stick.getAmount()).thenReturn(1);
    when(stick.getType()).thenReturn(Material.STICK);
    when(event2.getOffHandItem()).thenReturn(zeroItem);
    listener.onPlayerSwapHandItems(event2);
    verify(event2, never()).setCancelled(true);

    // main hand allowed, offhand allowed
    PlayerSwapHandItemsEvent event3 = mock(PlayerSwapHandItemsEvent.class);
    ItemStack ironSword = mock(ItemStack.class);
    TierKey ironKey = TierKey.of(EquipmentCategory.WEAPONS, "iron");
    when(event3.getPlayer()).thenReturn(player);
    when(event3.getMainHandItem()).thenReturn(ironSword);
    when(ironSword.getAmount()).thenReturn(1);
    when(ironSword.getType()).thenReturn(Material.IRON_SWORD);
    when(event3.getOffHandItem()).thenReturn(ironSword);
    when(queryService.isActionRestricted(ironKey, RestrictionType.INVENTORY_MOVE))
        .thenReturn(false);
    listener.onPlayerSwapHandItems(event3);
    verify(event3, never()).setCancelled(true);
  }

  @Test
  @DisplayName("Constructor rejects null arguments")
  void testConstructorNullChecks() {
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> new InventoryMoveRestrictionListener(null, feedback));
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> new InventoryMoveRestrictionListener(queryService, null));
  }
}
