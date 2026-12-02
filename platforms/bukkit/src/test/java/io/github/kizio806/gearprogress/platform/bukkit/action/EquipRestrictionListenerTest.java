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
import java.util.Set;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockDispenseArmorEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("EquipRestrictionListener Unit Tests")
class EquipRestrictionListenerTest {

  @BeforeAll
  static void beforeAll() {
    MockBukkitSetup.ensureInitialized();
  }

  private RestrictionQueryService queryService;
  private FeedbackNotifier feedback;
  private EquipRestrictionListener listener;

  @BeforeEach
  void setUp() {
    queryService = mock(RestrictionQueryService.class);
    feedback = mock(FeedbackNotifier.class);
    listener = new EquipRestrictionListener(queryService, feedback);
  }

  @Test
  @DisplayName("Right click equip is cancelled and notified when restricted")
  void testRightClickEquipRestricted() {
    PlayerInteractEvent event = mock(PlayerInteractEvent.class);
    Player player = mock(Player.class);
    ItemStack armor = mock(ItemStack.class);

    when(event.getAction()).thenReturn(Action.RIGHT_CLICK_AIR);
    when(event.getPlayer()).thenReturn(player);
    when(event.getItem()).thenReturn(armor);
    when(armor.getAmount()).thenReturn(1);
    when(armor.getType()).thenReturn(Material.DIAMOND_CHESTPLATE);

    TierKey key = TierKey.of(EquipmentCategory.ARMOR, "diamond");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(key, RestrictionType.EQUIP)).thenReturn(true);

    listener.onPlayerInteract(event);

    verify(event).setCancelled(true);
    verify(feedback).notifyRestricted(player, key, RestrictionType.EQUIP);
  }

  @Test
  @DisplayName("Inventory click into armor slot is cancelled when restricted")
  void testArmorSlotClickRestricted() {
    InventoryClickEvent event = mock(InventoryClickEvent.class);
    Player player = mock(Player.class);
    ItemStack cursor = mock(ItemStack.class);

    when(event.getWhoClicked()).thenReturn(player);
    when(event.getSlotType()).thenReturn(InventoryType.SlotType.ARMOR);
    when(event.getCursor()).thenReturn(cursor);
    when(event.getClick()).thenReturn(ClickType.LEFT);
    when(cursor.getAmount()).thenReturn(1);
    when(cursor.getType()).thenReturn(Material.NETHERITE_HELMET);

    TierKey key = TierKey.of(EquipmentCategory.ARMOR, "netherite");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(key, RestrictionType.EQUIP)).thenReturn(true);

    listener.onInventoryClick(event);

    verify(event).setCancelled(true);
    verify(feedback).notifyRestricted(player, key, RestrictionType.EQUIP);
  }

  @Test
  @DisplayName("Inventory shift click armor is cancelled when restricted")
  void testShiftClickArmorRestricted() {
    InventoryClickEvent event = mock(InventoryClickEvent.class);
    Player player = mock(Player.class);
    ItemStack item = mock(ItemStack.class);

    when(event.getWhoClicked()).thenReturn(player);
    when(event.getSlotType()).thenReturn(InventoryType.SlotType.CONTAINER);
    when(event.isShiftClick()).thenReturn(true);
    when(event.getCurrentItem()).thenReturn(item);
    when(item.getAmount()).thenReturn(1);
    when(item.getType()).thenReturn(Material.DIAMOND_BOOTS);

    TierKey key = TierKey.of(EquipmentCategory.ARMOR, "diamond");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(key, RestrictionType.EQUIP)).thenReturn(true);

    listener.onInventoryClick(event);

    verify(event).setCancelled(true);
    verify(feedback).notifyRestricted(player, key, RestrictionType.EQUIP);
  }

  @Test
  @DisplayName("Inventory drag into armor slot is cancelled when restricted")
  void testInventoryDragRestricted() {
    InventoryDragEvent event = mock(InventoryDragEvent.class);
    Player player = mock(Player.class);
    ItemStack cursor = mock(ItemStack.class);

    when(event.getWhoClicked()).thenReturn(player);
    when(event.getRawSlots()).thenReturn(Set.of(6)); // Chestplate slot
    when(event.getOldCursor()).thenReturn(cursor);
    when(cursor.getAmount()).thenReturn(1);
    when(cursor.getType()).thenReturn(Material.DIAMOND_CHESTPLATE);

    TierKey key = TierKey.of(EquipmentCategory.ARMOR, "diamond");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(key, RestrictionType.EQUIP)).thenReturn(true);

    listener.onInventoryDrag(event);

    verify(event).setCancelled(true);
    verify(feedback).notifyRestricted(player, key, RestrictionType.EQUIP);
  }

  @Test
  @DisplayName("Dispense armor onto player is cancelled when restricted")
  void testDispenseArmorRestricted() {
    BlockDispenseArmorEvent event = mock(BlockDispenseArmorEvent.class);
    Player player = mock(Player.class);
    ItemStack armor = mock(ItemStack.class);

    when(event.getTargetEntity()).thenReturn(player);
    when(event.getItem()).thenReturn(armor);
    when(armor.getAmount()).thenReturn(1);
    when(armor.getType()).thenReturn(Material.NETHERITE_CHESTPLATE);

    TierKey key = TierKey.of(EquipmentCategory.ARMOR, "netherite");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(key, RestrictionType.EQUIP)).thenReturn(true);

    listener.onDispenseArmor(event);

    verify(event).setCancelled(true);
  }

  @Test
  @DisplayName("Number key hotbar swap into armor slot is cancelled when restricted")
  void testNumberKeyHotbarSwapRestricted() {
    InventoryClickEvent event = mock(InventoryClickEvent.class);
    Player player = mock(Player.class);
    org.bukkit.inventory.PlayerInventory playerInv =
        mock(org.bukkit.inventory.PlayerInventory.class);
    ItemStack hotbarItem = mock(ItemStack.class);

    when(event.getWhoClicked()).thenReturn(player);
    when(event.getSlotType()).thenReturn(InventoryType.SlotType.ARMOR);
    when(event.getClick()).thenReturn(ClickType.NUMBER_KEY);
    when(event.getHotbarButton()).thenReturn(2);
    when(player.getInventory()).thenReturn(playerInv);
    when(playerInv.getItem(2)).thenReturn(hotbarItem);
    when(hotbarItem.getAmount()).thenReturn(1);
    when(hotbarItem.getType()).thenReturn(Material.NETHERITE_BOOTS);

    TierKey key = TierKey.of(EquipmentCategory.ARMOR, "netherite");
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(key, RestrictionType.EQUIP)).thenReturn(true);

    listener.onInventoryClick(event);

    verify(event).setCancelled(true);
    verify(feedback).notifyRestricted(player, key, RestrictionType.EQUIP);
  }

  @Test
  @DisplayName("Non-restricted actions and bypass permissions pass without cancellation")
  void testAllowedAndBypassActions() {
    Player player = mock(Player.class);
    when(feedback.canBypass(player)).thenReturn(true);

    PlayerInteractEvent interactEvent = mock(PlayerInteractEvent.class);
    when(interactEvent.getAction()).thenReturn(Action.RIGHT_CLICK_AIR);
    when(interactEvent.getPlayer()).thenReturn(player);
    ItemStack armor = mock(ItemStack.class);
    when(armor.getAmount()).thenReturn(1);
    when(armor.getType()).thenReturn(Material.DIAMOND_CHESTPLATE);
    when(interactEvent.getItem()).thenReturn(armor);
    listener.onPlayerInteract(interactEvent);
    verify(interactEvent, org.mockito.Mockito.never()).setCancelled(true);

    PlayerInteractEvent leftClick = mock(PlayerInteractEvent.class);
    when(leftClick.getAction()).thenReturn(Action.LEFT_CLICK_AIR);
    listener.onPlayerInteract(leftClick);
    verify(leftClick, org.mockito.Mockito.never()).setCancelled(true);

    Player nonBypassPlayer = mock(Player.class);
    when(feedback.canBypass(nonBypassPlayer)).thenReturn(false);
    PlayerInteractEvent swordInteract = mock(PlayerInteractEvent.class);
    when(swordInteract.getAction()).thenReturn(Action.RIGHT_CLICK_AIR);
    when(swordInteract.getPlayer()).thenReturn(nonBypassPlayer);
    ItemStack sword = mock(ItemStack.class);
    when(sword.getAmount()).thenReturn(1);
    when(sword.getType()).thenReturn(Material.DIAMOND_SWORD);
    when(swordInteract.getItem()).thenReturn(sword);
    listener.onPlayerInteract(swordInteract);
    verify(swordInteract, org.mockito.Mockito.never()).setCancelled(true);

    InventoryDragEvent dragEvent = mock(InventoryDragEvent.class);
    when(dragEvent.getWhoClicked()).thenReturn(nonBypassPlayer);
    when(dragEvent.getRawSlots()).thenReturn(Set.of(12, 13));
    listener.onInventoryDrag(dragEvent);
    verify(dragEvent, org.mockito.Mockito.never()).setCancelled(true);

    BlockDispenseArmorEvent dispenseEvent = mock(BlockDispenseArmorEvent.class);
    org.bukkit.entity.ArmorStand stand = mock(org.bukkit.entity.ArmorStand.class);
    when(dispenseEvent.getTargetEntity()).thenReturn(stand);
    listener.onDispenseArmor(dispenseEvent);
    verify(dispenseEvent, org.mockito.Mockito.never()).setCancelled(true);
  }

  @Test
  @DisplayName("Inventory click ignores non-player and bypassed viewers")
  void testInventoryClickIgnoresNonPlayerAndBypass() {
    InventoryClickEvent nonPlayerEvent = mock(InventoryClickEvent.class);
    when(nonPlayerEvent.getWhoClicked()).thenReturn(mock(HumanEntity.class));

    listener.onInventoryClick(nonPlayerEvent);

    verifyNoInteractions(feedback, queryService);

    InventoryClickEvent bypassEvent = mock(InventoryClickEvent.class);
    Player bypassed = mock(Player.class);
    when(bypassEvent.getWhoClicked()).thenReturn(bypassed);
    when(feedback.canBypass(bypassed)).thenReturn(true);

    listener.onInventoryClick(bypassEvent);

    verify(bypassEvent, never()).setCancelled(true);
  }

  @Test
  @DisplayName("Inventory click leaves empty and unrestricted armor cursor allowed")
  void testInventoryClickAllowedCursor() {
    InventoryClickEvent emptyEvent = mock(InventoryClickEvent.class);
    Player player = mock(Player.class);
    when(emptyEvent.getWhoClicked()).thenReturn(player);
    when(feedback.canBypass(player)).thenReturn(false);
    when(emptyEvent.getSlotType()).thenReturn(InventoryType.SlotType.ARMOR);
    when(emptyEvent.getCursor()).thenReturn(null);

    listener.onInventoryClick(emptyEvent);

    verify(emptyEvent, never()).setCancelled(true);

    InventoryClickEvent allowedEvent = mock(InventoryClickEvent.class);
    ItemStack armor = mock(ItemStack.class);
    TierKey key = TierKey.of(EquipmentCategory.ARMOR, "diamond");
    when(allowedEvent.getWhoClicked()).thenReturn(player);
    when(allowedEvent.getSlotType()).thenReturn(InventoryType.SlotType.ARMOR);
    when(allowedEvent.getCursor()).thenReturn(armor);
    when(allowedEvent.getClick()).thenReturn(ClickType.LEFT);
    when(allowedEvent.isShiftClick()).thenReturn(false);
    when(armor.getAmount()).thenReturn(1);
    when(armor.getType()).thenReturn(Material.DIAMOND_CHESTPLATE);
    when(queryService.isActionRestricted(key, RestrictionType.EQUIP)).thenReturn(false);

    listener.onInventoryClick(allowedEvent);

    verify(allowedEvent, never()).setCancelled(true);
  }

  @Test
  @DisplayName("Inventory drag ignores non-player, bypass, and non-armor targets")
  void testInventoryDragIgnoresNonRestrictedCases() {
    InventoryDragEvent nonPlayerEvent = mock(InventoryDragEvent.class);
    when(nonPlayerEvent.getWhoClicked()).thenReturn(mock(HumanEntity.class));
    listener.onInventoryDrag(nonPlayerEvent);
    verifyNoInteractions(feedback, queryService);

    InventoryDragEvent bypassEvent = mock(InventoryDragEvent.class);
    Player bypassed = mock(Player.class);
    when(bypassEvent.getWhoClicked()).thenReturn(bypassed);
    when(feedback.canBypass(bypassed)).thenReturn(true);
    listener.onInventoryDrag(bypassEvent);
    verify(bypassEvent, never()).setCancelled(true);

    InventoryDragEvent nonArmorEvent = mock(InventoryDragEvent.class);
    Player player = mock(Player.class);
    when(nonArmorEvent.getWhoClicked()).thenReturn(player);
    when(feedback.canBypass(player)).thenReturn(false);
    when(nonArmorEvent.getRawSlots()).thenReturn(Set.of(12, 13));
    listener.onInventoryDrag(nonArmorEvent);
    verify(nonArmorEvent, never()).setCancelled(true);
  }

  @Test
  @DisplayName("Dispense armor ignores non-player, bypass, and allowed cases")
  void testDispenseArmorIgnoresNonRestrictedCases() {
    BlockDispenseArmorEvent nonPlayerEvent = mock(BlockDispenseArmorEvent.class);
    when(nonPlayerEvent.getTargetEntity()).thenReturn(mock(org.bukkit.entity.ArmorStand.class));
    listener.onDispenseArmor(nonPlayerEvent);
    verifyNoInteractions(feedback, queryService);

    BlockDispenseArmorEvent bypassEvent = mock(BlockDispenseArmorEvent.class);
    Player bypassed = mock(Player.class);
    when(bypassEvent.getTargetEntity()).thenReturn(bypassed);
    when(feedback.canBypass(bypassed)).thenReturn(true);
    listener.onDispenseArmor(bypassEvent);
    verify(bypassEvent, never()).setCancelled(true);

    BlockDispenseArmorEvent allowedEvent = mock(BlockDispenseArmorEvent.class);
    Player player = mock(Player.class);
    ItemStack armor = mock(ItemStack.class);
    TierKey key = TierKey.of(EquipmentCategory.ARMOR, "diamond");
    when(allowedEvent.getTargetEntity()).thenReturn(player);
    when(allowedEvent.getItem()).thenReturn(armor);
    when(armor.getAmount()).thenReturn(1);
    when(armor.getType()).thenReturn(Material.DIAMOND_CHESTPLATE);
    when(feedback.canBypass(player)).thenReturn(false);
    when(queryService.isActionRestricted(key, RestrictionType.EQUIP)).thenReturn(false);
    listener.onDispenseArmor(allowedEvent);

    verify(allowedEvent, never()).setCancelled(true);
  }

  @Test
  @DisplayName("PlayerInteract handles RIGHT_CLICK_BLOCK, amount <= 0, unclassified, and elytra")
  void testPlayerInteractAdditionalBranches() {
    Player player = mock(Player.class);
    when(feedback.canBypass(player)).thenReturn(false);

    // RIGHT_CLICK_BLOCK with restricted armor
    PlayerInteractEvent blockClick = mock(PlayerInteractEvent.class);
    ItemStack chestplate = mock(ItemStack.class);
    when(blockClick.getAction()).thenReturn(Action.RIGHT_CLICK_BLOCK);
    when(blockClick.getPlayer()).thenReturn(player);
    when(blockClick.getItem()).thenReturn(chestplate);
    when(chestplate.getAmount()).thenReturn(1);
    when(chestplate.getType()).thenReturn(Material.DIAMOND_CHESTPLATE);
    TierKey diamondArmor = TierKey.of(EquipmentCategory.ARMOR, "diamond");
    when(queryService.isActionRestricted(diamondArmor, RestrictionType.EQUIP)).thenReturn(true);

    listener.onPlayerInteract(blockClick);
    verify(blockClick).setCancelled(true);

    // Item null
    PlayerInteractEvent nullItemEvent = mock(PlayerInteractEvent.class);
    when(nullItemEvent.getAction()).thenReturn(Action.RIGHT_CLICK_AIR);
    when(nullItemEvent.getItem()).thenReturn(null);
    listener.onPlayerInteract(nullItemEvent);
    verify(nullItemEvent, never()).setCancelled(true);

    // Item amount <= 0
    PlayerInteractEvent zeroAmountEvent = mock(PlayerInteractEvent.class);
    ItemStack zeroItem = mock(ItemStack.class);
    when(zeroAmountEvent.getAction()).thenReturn(Action.RIGHT_CLICK_AIR);
    when(zeroAmountEvent.getItem()).thenReturn(zeroItem);
    when(zeroItem.getAmount()).thenReturn(0);

    listener.onPlayerInteract(zeroAmountEvent);
    verify(zeroAmountEvent, never()).setCancelled(true);

    // Allowed armor
    PlayerInteractEvent allowedArmorEvent = mock(PlayerInteractEvent.class);
    ItemStack ironChestplate = mock(ItemStack.class);
    when(allowedArmorEvent.getAction()).thenReturn(Action.RIGHT_CLICK_AIR);
    when(allowedArmorEvent.getPlayer()).thenReturn(player);
    when(allowedArmorEvent.getItem()).thenReturn(ironChestplate);
    when(ironChestplate.getAmount()).thenReturn(1);
    when(ironChestplate.getType()).thenReturn(Material.IRON_CHESTPLATE);
    when(queryService.isActionRestricted(
            TierKey.of(EquipmentCategory.ARMOR, "iron"), RestrictionType.EQUIP))
        .thenReturn(false);

    listener.onPlayerInteract(allowedArmorEvent);
    verify(allowedArmorEvent, never()).setCancelled(true);

    // Unclassified item
    PlayerInteractEvent unclassifiedEvent = mock(PlayerInteractEvent.class);
    ItemStack stick = mock(ItemStack.class);
    when(unclassifiedEvent.getAction()).thenReturn(Action.RIGHT_CLICK_AIR);
    when(unclassifiedEvent.getPlayer()).thenReturn(player);
    when(unclassifiedEvent.getItem()).thenReturn(stick);
    when(stick.getAmount()).thenReturn(1);
    when(stick.getType()).thenReturn(Material.STICK);

    listener.onPlayerInteract(unclassifiedEvent);
    verify(unclassifiedEvent, never()).setCancelled(true);

    // Elytra equip restricted
    PlayerInteractEvent elytraEvent = mock(PlayerInteractEvent.class);
    ItemStack elytra = mock(ItemStack.class);
    when(elytraEvent.getAction()).thenReturn(Action.RIGHT_CLICK_AIR);
    when(elytraEvent.getPlayer()).thenReturn(player);
    when(elytraEvent.getItem()).thenReturn(elytra);
    when(elytra.getAmount()).thenReturn(1);
    when(elytra.getType()).thenReturn(Material.ELYTRA);
    TierKey elytraKey = TierKey.of(EquipmentCategory.ELYTRA, "default");
    when(queryService.isActionRestricted(elytraKey, RestrictionType.EQUIP)).thenReturn(true);

    listener.onPlayerInteract(elytraEvent);
    verify(elytraEvent).setCancelled(true);
    verify(feedback).notifyRestricted(player, elytraKey, RestrictionType.EQUIP);
  }

  @Test
  @DisplayName(
      "InventoryClick handles negative hotbar button, null/zero hotbar item, and unclassified cursor")
  void testInventoryClickHotbarAndCursorEdges() {
    Player player = mock(Player.class);
    when(feedback.canBypass(player)).thenReturn(false);

    // Negative hotbar button
    InventoryClickEvent negHotbarEvent = mock(InventoryClickEvent.class);
    when(negHotbarEvent.getWhoClicked()).thenReturn(player);
    when(negHotbarEvent.getSlotType()).thenReturn(InventoryType.SlotType.ARMOR);
    when(negHotbarEvent.getClick()).thenReturn(ClickType.NUMBER_KEY);
    when(negHotbarEvent.getHotbarButton()).thenReturn(-1);
    when(negHotbarEvent.getCursor()).thenReturn(null);

    listener.onInventoryClick(negHotbarEvent);
    verify(negHotbarEvent, never()).setCancelled(true);

    // Hotbar item with amount <= 0
    InventoryClickEvent zeroHotbarEvent = mock(InventoryClickEvent.class);
    org.bukkit.inventory.PlayerInventory playerInv =
        mock(org.bukkit.inventory.PlayerInventory.class);
    ItemStack zeroHotbarItem = mock(ItemStack.class);
    when(zeroHotbarEvent.getWhoClicked()).thenReturn(player);
    when(zeroHotbarEvent.getSlotType()).thenReturn(InventoryType.SlotType.ARMOR);
    when(zeroHotbarEvent.getClick()).thenReturn(ClickType.NUMBER_KEY);
    when(zeroHotbarEvent.getHotbarButton()).thenReturn(1);
    when(player.getInventory()).thenReturn(playerInv);
    when(playerInv.getItem(1)).thenReturn(zeroHotbarItem);
    when(zeroHotbarItem.getAmount()).thenReturn(0);

    listener.onInventoryClick(zeroHotbarEvent);
    verify(zeroHotbarEvent, never()).setCancelled(true);

    // Unclassified cursor in armor slot
    InventoryClickEvent stickCursorEvent = mock(InventoryClickEvent.class);
    ItemStack stick = mock(ItemStack.class);
    when(stickCursorEvent.getWhoClicked()).thenReturn(player);
    when(stickCursorEvent.getSlotType()).thenReturn(InventoryType.SlotType.ARMOR);
    when(stickCursorEvent.getCursor()).thenReturn(stick);
    when(stickCursorEvent.getClick()).thenReturn(ClickType.LEFT);
    when(stick.getAmount()).thenReturn(1);
    when(stick.getType()).thenReturn(Material.STICK);

    listener.onInventoryClick(stickCursorEvent);
    verify(stickCursorEvent, never()).setCancelled(true);
  }

  @Test
  @DisplayName(
      "InventoryClick shift-click handles zero amount, unclassified, weapons, elytra, and allowed armor")
  void testInventoryClickShiftClickEdges() {
    Player player = mock(Player.class);
    when(feedback.canBypass(player)).thenReturn(false);

    // Shift click null item
    InventoryClickEvent nullShiftEvent = mock(InventoryClickEvent.class);
    when(nullShiftEvent.getWhoClicked()).thenReturn(player);
    when(nullShiftEvent.isShiftClick()).thenReturn(true);
    when(nullShiftEvent.getCurrentItem()).thenReturn(null);

    listener.onInventoryClick(nullShiftEvent);
    verify(nullShiftEvent, never()).setCancelled(true);

    // Shift click zero amount
    InventoryClickEvent zeroShiftEvent = mock(InventoryClickEvent.class);
    ItemStack zeroItem = mock(ItemStack.class);
    when(zeroShiftEvent.getWhoClicked()).thenReturn(player);
    when(zeroShiftEvent.isShiftClick()).thenReturn(true);
    when(zeroShiftEvent.getCurrentItem()).thenReturn(zeroItem);
    when(zeroItem.getAmount()).thenReturn(0);

    listener.onInventoryClick(zeroShiftEvent);
    verify(zeroShiftEvent, never()).setCancelled(true);

    // Shift click unclassified item (stick)
    InventoryClickEvent stickShiftEvent = mock(InventoryClickEvent.class);
    ItemStack stick = mock(ItemStack.class);
    when(stickShiftEvent.getWhoClicked()).thenReturn(player);
    when(stickShiftEvent.isShiftClick()).thenReturn(true);
    when(stickShiftEvent.getCurrentItem()).thenReturn(stick);
    when(stick.getAmount()).thenReturn(1);
    when(stick.getType()).thenReturn(Material.STICK);

    listener.onInventoryClick(stickShiftEvent);
    verify(stickShiftEvent, never()).setCancelled(true);

    // Shift click sword (category != ARMOR && category != ELYTRA)
    InventoryClickEvent swordShiftEvent = mock(InventoryClickEvent.class);
    ItemStack sword = mock(ItemStack.class);
    when(swordShiftEvent.getWhoClicked()).thenReturn(player);
    when(swordShiftEvent.isShiftClick()).thenReturn(true);
    when(swordShiftEvent.getCurrentItem()).thenReturn(sword);
    when(sword.getAmount()).thenReturn(1);
    when(sword.getType()).thenReturn(Material.DIAMOND_SWORD);

    listener.onInventoryClick(swordShiftEvent);
    verify(swordShiftEvent, never()).setCancelled(true);

    // Shift click elytra restricted
    InventoryClickEvent elytraShiftEvent = mock(InventoryClickEvent.class);
    ItemStack elytra = mock(ItemStack.class);
    when(elytraShiftEvent.getWhoClicked()).thenReturn(player);
    when(elytraShiftEvent.isShiftClick()).thenReturn(true);
    when(elytraShiftEvent.getCurrentItem()).thenReturn(elytra);
    when(elytra.getAmount()).thenReturn(1);
    when(elytra.getType()).thenReturn(Material.ELYTRA);
    TierKey elytraKey = TierKey.of(EquipmentCategory.ELYTRA, "default");
    when(queryService.isActionRestricted(elytraKey, RestrictionType.EQUIP)).thenReturn(true);

    listener.onInventoryClick(elytraShiftEvent);
    verify(elytraShiftEvent).setCancelled(true);
    verify(feedback).notifyRestricted(player, elytraKey, RestrictionType.EQUIP);

    // Shift click armor unrestricted
    InventoryClickEvent allowedArmorEvent = mock(InventoryClickEvent.class);
    ItemStack allowedArmor = mock(ItemStack.class);
    TierKey diamondArmor = TierKey.of(EquipmentCategory.ARMOR, "diamond");
    when(allowedArmorEvent.getWhoClicked()).thenReturn(player);
    when(allowedArmorEvent.isShiftClick()).thenReturn(true);
    when(allowedArmorEvent.getCurrentItem()).thenReturn(allowedArmor);
    when(allowedArmor.getAmount()).thenReturn(1);
    when(allowedArmor.getType()).thenReturn(Material.DIAMOND_BOOTS);
    when(queryService.isActionRestricted(diamondArmor, RestrictionType.EQUIP)).thenReturn(false);

    listener.onInventoryClick(allowedArmorEvent);
    verify(allowedArmorEvent, never()).setCancelled(true);
  }

  @Test
  @DisplayName("InventoryDrag handles zero amount, unclassified cursor, and allowed armor")
  void testInventoryDragEdgeCases() {
    Player player = mock(Player.class);
    when(feedback.canBypass(player)).thenReturn(false);

    // Drag with null cursor
    InventoryDragEvent nullDrag = mock(InventoryDragEvent.class);
    when(nullDrag.getWhoClicked()).thenReturn(player);
    when(nullDrag.getRawSlots()).thenReturn(Set.of(5));
    when(nullDrag.getOldCursor()).thenReturn(null);

    listener.onInventoryDrag(nullDrag);
    verify(nullDrag, never()).setCancelled(true);

    // Drag with cursor amount <= 0
    InventoryDragEvent zeroDrag = mock(InventoryDragEvent.class);
    ItemStack zeroCursor = mock(ItemStack.class);
    when(zeroDrag.getWhoClicked()).thenReturn(player);
    when(zeroDrag.getRawSlots()).thenReturn(Set.of(5)); // Helmet slot
    when(zeroDrag.getOldCursor()).thenReturn(zeroCursor);
    when(zeroCursor.getAmount()).thenReturn(0);

    listener.onInventoryDrag(zeroDrag);
    verify(zeroDrag, never()).setCancelled(true);

    // Drag with unclassified cursor (stick)
    InventoryDragEvent stickDrag = mock(InventoryDragEvent.class);
    ItemStack stick = mock(ItemStack.class);
    when(stickDrag.getWhoClicked()).thenReturn(player);
    when(stickDrag.getRawSlots()).thenReturn(Set.of(5));
    when(stickDrag.getOldCursor()).thenReturn(stick);
    when(stick.getAmount()).thenReturn(1);
    when(stick.getType()).thenReturn(Material.STICK);

    listener.onInventoryDrag(stickDrag);
    verify(stickDrag, never()).setCancelled(true);

    // Drag with allowed armor
    InventoryDragEvent allowedDrag = mock(InventoryDragEvent.class);
    ItemStack ironHelmet = mock(ItemStack.class);
    TierKey ironKey = TierKey.of(EquipmentCategory.ARMOR, "iron");
    when(allowedDrag.getWhoClicked()).thenReturn(player);
    when(allowedDrag.getRawSlots()).thenReturn(Set.of(5));
    when(allowedDrag.getOldCursor()).thenReturn(ironHelmet);
    when(ironHelmet.getAmount()).thenReturn(1);
    when(ironHelmet.getType()).thenReturn(Material.IRON_HELMET);
    when(queryService.isActionRestricted(ironKey, RestrictionType.EQUIP)).thenReturn(false);

    listener.onInventoryDrag(allowedDrag);
    verify(allowedDrag, never()).setCancelled(true);
  }

  @Test
  @DisplayName("DispenseArmor handles unclassified items")
  void testDispenseArmorUnclassified() {
    BlockDispenseArmorEvent event = mock(BlockDispenseArmorEvent.class);
    Player player = mock(Player.class);
    ItemStack stick = mock(ItemStack.class);

    when(event.getTargetEntity()).thenReturn(player);
    when(event.getItem()).thenReturn(stick);
    when(stick.getAmount()).thenReturn(1);
    when(stick.getType()).thenReturn(Material.STICK);
    when(feedback.canBypass(player)).thenReturn(false);

    listener.onDispenseArmor(event);
    verify(event, never()).setCancelled(true);
  }

  @Test
  @DisplayName("Constructor rejects null arguments")
  void testConstructorNullChecks() {
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> new EquipRestrictionListener(null, feedback));
    org.junit.jupiter.api.Assertions.assertThrows(
        NullPointerException.class, () -> new EquipRestrictionListener(queryService, null));
  }
}
