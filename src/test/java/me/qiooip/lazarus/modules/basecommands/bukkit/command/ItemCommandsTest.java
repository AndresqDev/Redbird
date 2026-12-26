package me.qiooip.lazarus.modules.basecommands.bukkit.command;

import me.qiooip.lazarus.modules.basecommands.support.BaseCommandsTestSupport;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsConsole;
import me.qiooip.lazarus.modules.basecommands.support.FakeBaseCommandsPlayer;
import me.qiooip.lazarus.modules.basecommands.support.TestBaseCommandsEnchantments;
import me.qiooip.lazarus.modules.basecommands.support.TestBaseCommandsItem;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemCommandsTest extends BaseCommandsTestSupport {

    @Test
    void enchantPreservesOrderPermissionsLevelsRemovalAndCompletion() {
        EnchantCommandHandler handler = new EnchantCommandHandler(this.context());
        Enchantment sharpness = TestBaseCommandsEnchantments.DAMAGE_ALL;
        this.fixture.text.enchantIds.put("SHARPNESS", "DAMAGE_ALL");
        this.fixture.text.enchantNames.put(sharpness, "ESharp");

        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "enchant", new String[]{"sharpness", "1"});
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.messages());
        FakeBaseCommandsConsole allowedConsole = new FakeBaseCommandsConsole()
            .permission("lazarus.enchant");
        handler.execute(allowedConsole.asConsole(), "enchant", new String[]{"sharpness", "1"});
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"),
            allowedConsole.messages());

        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "enchant", new String[]{"sharpness", "1"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.enchant");
        handler.execute(player.asPlayer(), "enchant", new String[]{"sharpness"});
        assertEquals(Collections.singletonList("PENCHANT_USAGE"), player.messages());

        player.clearMessages();
        TestBaseCommandsItem sword = new TestBaseCommandsItem(Material.DIAMOND_SWORD);
        this.fixture.items.itemNames.put(sword, "Sword");
        player.hand = new TestBaseCommandsItem(Material.AIR);
        handler.execute(player.asPlayer(), "enchant", new String[]{"sharpness", "2"});
        assertEquals(Collections.singletonList("PITEMS_NOT_HOLDING"), player.messages());

        player.clearMessages();
        player.hand = sword;
        handler.execute(player.asPlayer(), "enchant", new String[]{"sharpness", "abc"});
        assertEquals(Collections.singletonList("PCOMMANDS_INVALID_NUMBER"), player.messages());
        assertFalse(sword.containsEnchantment(sharpness));

        player.clearMessages();
        handler.execute(player.asPlayer(), "enchant", new String[]{"sharpness", "8"});
        assertEquals(Collections.singletonList("PENCHANT_NON_OP_LIMIT"), player.messages());
        assertFalse(sword.containsEnchantment(sharpness));

        player.op = true;
        player.clearMessages();
        handler.execute(player.asPlayer(), "enchant", new String[]{"SHARPNESS", "8"});
        assertEquals(8, sword.getEnchantmentLevel(sharpness));
        assertEquals(Collections.singletonList(message("ENCHANTED Sword")),
            player.messages());

        player.clearMessages();
        sword.removeEnchantment(sharpness);
        handler.execute(player.asPlayer(), "enchant", new String[]{"sharpness", "-3"});
        assertEquals(3, sword.getEnchantmentLevel(sharpness));
        assertEquals(Collections.singletonList(message("ENCHANTED Sword")),
            player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "enchant", new String[]{"unknown", "1"});
        assertEquals(Collections.singletonList(message("ENCHANT_MISSING unknown")),
            player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "enchant", new String[]{"sharpness", "0"});
        assertFalse(sword.containsEnchantment(sharpness));
        assertEquals(Collections.singletonList(message("REMOVED Sword ESharp")),
            player.messages());

        assertTrue(handler.tabComplete(denied.asPlayer(), "enchant", new String[]{"s"}).isEmpty());
        assertTrue(handler.tabComplete(player.asPlayer(), "enchant", new String[0]).isEmpty());
        assertTrue(handler.tabComplete(player.asPlayer(), "enchant",
            new String[]{"sharpness", "1"}).isEmpty());
        assertEquals(Collections.singletonList("SHARPNESS"),
            handler.tabComplete(player.asPlayer(), "enchant", new String[]{"s"}));
        assertEquals(Collections.singletonList("AQUA_AFFINITY"),
            handler.tabComplete(player.asPlayer(), "enchant", new String[]{"a"}));
    }

    @Test
    void giveNormalAmountsValidationAndInventoryFullRejection() {
        GiveCommandHandler handler = new GiveCommandHandler(this.context());
        this.fixture.items.parsedItems.put("Sword", new TestBaseCommandsItem(Material.DIAMOND_SWORD));
        this.fixture.items.parsedItems.put("Stone", new TestBaseCommandsItem(Material.STONE));
        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "give", new String[]{"Target"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());

        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole()
            .permission("lazarus.give");
        handler.execute(console.asConsole(), "give", new String[]{"Target"});
        assertEquals(Collections.singletonList("PGIVE_USAGE"), console.messages());

        FakeBaseCommandsPlayer sender = this.join("Sender").permission("lazarus.give");
        FakeBaseCommandsPlayer target = this.join("Target");
        handler.execute(sender.asPlayer(), "give", new String[]{"Ghost", "Stone"});
        assertEquals(Collections.singletonList(message("NOT_ONLINE Ghost")),
            sender.messages());

        sender.clearMessages();
        handler.execute(sender.asPlayer(), "give", new String[]{"Target", "Missing"});
        assertEquals(Collections.singletonList(message("GIVE_INVALID Missing")),
            sender.messages());

        sender.clearMessages();
        handler.execute(sender.asPlayer(), "give", new String[]{"Target", "Sword"});
        TestBaseCommandsItem sword = (TestBaseCommandsItem) this.fixture.items.parsedItems.get("Sword");
        assertEquals(64, sword.getAmount());
        assertEquals(1, target.addedItems.size());
        assertSame(sword, target.addedItems.get(0));
        assertEquals(Collections.singletonList(target.asPlayer()),
            this.fixture.items.updatedInventories);
        assertEquals(Collections.singletonList(message("GIVE_SENDER Target ItemName 64")),
            sender.messages());
        assertEquals(Collections.singletonList(message("GIVE_OTHERS Sender ItemName 64")),
            target.messages());

        sender.clearMessages();
        target.clearMessages();
        TestBaseCommandsItem stone = new TestBaseCommandsItem(Material.STONE);
        this.fixture.items.itemNames.put(stone, "Rock");
        this.fixture.items.parsedItems.put("stone2", stone);
        handler.execute(sender.asPlayer(), "give", new String[]{"Target", "stone2", "5", "extra"});
        assertEquals(5, stone.getAmount());
        assertEquals(Collections.singletonList(message("GIVE_SENDER Target Rock 5")),
            sender.messages());
        assertEquals(Collections.singletonList(message("GIVE_OTHERS Sender Rock 5")),
            target.messages());

        sender.clearMessages();
        int added = target.addedItems.size();
        handler.execute(sender.asPlayer(), "give", new String[]{"Target", "Sword", "bad"});
        assertEquals(Collections.singletonList("PCOMMANDS_INVALID_NUMBER"), sender.messages());
        assertEquals(added, target.addedItems.size());

        sender.clearMessages();
        FakeBaseCommandsPlayer full = this.join("Full").fillContents();
        handler.execute(sender.asPlayer(), "give", new String[]{"Full", "Sword"});
        assertEquals(Collections.singletonList(message("GIVE_FULL Full")),
            sender.messages());
        assertTrue(full.addedItems.isEmpty());

        this.fixture.settings.kitmapModeEnabled = true;
        sender.clearMessages();
        handler.execute(sender.asPlayer(), "give", new String[]{"Full", "Sword"});
        assertEquals(Collections.singletonList(message("GIVE_FULL Full")),
            sender.messages());
    }

    @Test
    void giveKitmapFullInventoryUsesSplashRemovalOrDrops() {
        GiveCommandHandler handler = new GiveCommandHandler(this.context());
        FakeBaseCommandsPlayer sender = this.join("Sender").permission("lazarus.give");
        FakeBaseCommandsPlayer target = this.join("Target").fillContents();
        TestBaseCommandsItem item = new TestBaseCommandsItem(Material.DIAMOND_SWORD);
        this.fixture.items.parsedItems.put("Sword", item);
        this.fixture.settings.kitmapModeEnabled = true;
        this.fixture.settings.kitmapKillstreakEnabled = true;

        this.fixture.items.removeSplashResult = true;
        handler.execute(sender.asPlayer(), "give", new String[]{"Target", "Sword"});
        assertEquals(Collections.singletonList(target.inventory()),
            this.fixture.items.splashInventories);
        assertEquals(1, target.addedItems.size());
        assertTrue(this.fixture.items.updatedInventories.contains(target.asPlayer()));

        sender.clearMessages();
        FakeBaseCommandsPlayer dropTarget = this.join("DropTarget").fillContents();
        this.fixture.items.removeSplashResult = false;
        handler.execute(sender.asPlayer(), "give", new String[]{"DropTarget", "Sword"});
        assertTrue(dropTarget.addedItems.isEmpty());
        assertTrue(this.fixture.items.updatedInventories.stream()
            .noneMatch(player -> player == dropTarget.asPlayer()));
        assertEquals(Collections.singletonList(item), this.world.droppedItems);
        assertEquals(1, this.world.droppedLocations.size());
        assertEquals(Collections.singletonList(message("GIVE_SENDER DropTarget ItemName 64")),
            sender.messages());

        sender.clearMessages();
        FakeBaseCommandsPlayer fullTarget = this.join("FullTarget").fillContents();
        this.fixture.settings.kitmapKillstreakEnabled = false;
        handler.execute(sender.asPlayer(), "give", new String[]{"FullTarget", "Sword"});
        assertEquals(Collections.singletonList(message("GIVE_FULL FullTarget")),
            sender.messages());
        assertTrue(fullTarget.addedItems.isEmpty());
    }

    @Test
    void itemValidatesOrderInventoryAndAmounts() {
        ItemCommandHandler handler = new ItemCommandHandler(this.context());
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "item", new String[]{"Sword"});
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.messages());

        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "item", new String[]{"Sword"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.item");
        handler.execute(player.asPlayer(), "i", new String[0]);
        assertEquals(Collections.singletonList("PITEM_USAGE"), player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "item", new String[]{"Missing"});
        assertEquals(Collections.singletonList(message("ITEM_INVALID Missing")),
            player.messages());

        player.clearMessages();
        TestBaseCommandsItem sword = new TestBaseCommandsItem(Material.DIAMOND_SWORD);
        this.fixture.items.parsedItems.put("Sword", sword);
        this.fixture.items.itemNames.put(sword, "Sword");
        handler.execute(player.asPlayer(), "item", new String[]{"Sword"});
        assertEquals(64, sword.getAmount());
        assertEquals(Collections.singletonList(message("ITEM_RECEIVED Sword 64")),
            player.messages());
        assertEquals(1, player.addedItems.size());
        assertEquals(Collections.singletonList(player.asPlayer()),
            this.fixture.items.updatedInventories);

        player.clearMessages();
        handler.execute(player.asPlayer(), "i", new String[]{"Sword", "3", "ignored"});
        assertEquals(3, sword.getAmount());
        assertEquals(Collections.singletonList(message("ITEM_RECEIVED Sword 3")),
            player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "item", new String[]{"Sword", "abc"});
        assertEquals(Collections.singletonList("PCOMMANDS_INVALID_NUMBER"), player.messages());

        player.clearMessages();
        player.fillContents();
        handler.execute(player.asPlayer(), "item", new String[]{"Sword", "abc"});
        assertEquals(Collections.singletonList("PCOMMANDS_INVALID_NUMBER"), player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "item", new String[]{"Sword"});
        assertEquals(Collections.singletonList("PITEM_INVENTORY_FULL"), player.messages());
    }

    @Test
    void moreRequiresHeldItemAndSetsAmount64() {
        MoreCommandHandler handler = new MoreCommandHandler(this.context());
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "more", new String[0]);
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.messages());

        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "more", new String[0]);
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.more");
        handler.execute(player.asPlayer(), "more", new String[0]);
        assertEquals(Collections.singletonList("PITEMS_NOT_HOLDING"), player.messages());

        player.clearMessages();
        player.hand = new TestBaseCommandsItem(Material.AIR);
        handler.execute(player.asPlayer(), "more", new String[0]);
        assertEquals(Collections.singletonList("PITEMS_NOT_HOLDING"), player.messages());

        player.clearMessages();
        TestBaseCommandsItem stack = new TestBaseCommandsItem(Material.STONE, 3, 0);
        player.hand = stack;
        player.getItemInHandCalls = 0;
        handler.execute(player.asPlayer(), "more", new String[]{"ignored"});
        assertEquals(64, stack.getAmount());
        assertEquals(2, player.getItemInHandCalls);
        assertEquals(Collections.singletonList("PMORE_COMMAND_MESSAGE"), player.messages());
    }

    @Test
    void renameChecksLengthBlacklistAndAppliesDisplayName() {
        RenameCommandHandler handler = new RenameCommandHandler(this.context());
        this.fixture.settings.renameMaxLength = 10;
        this.fixture.settings.renameBlacklistedWords = Arrays.asList("bad", "word");
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "rename", new String[]{"name"});
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.messages());

        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "rename", new String[]{"name"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.rename");
        handler.execute(player.asPlayer(), "rename", new String[0]);
        assertEquals(Collections.singletonList("PRENAME_USAGE"), player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "rename", new String[]{"Name"});
        assertEquals(Collections.singletonList("PITEMS_NOT_HOLDING"), player.messages());

        player.clearMessages();
        TestBaseCommandsItem item = new TestBaseCommandsItem(Material.DIAMOND_SWORD);
        player.hand = item;
        handler.execute(player.asPlayer(), "rename", new String[]{"Hello", "&cWorld"});
        assertEquals(Collections.singletonList(message("RENAME_LEN 10")), player.messages());
        assertTrue(this.fixture.items.displayNames.isEmpty());

        player.clearMessages();
        this.fixture.settings.renameMaxLength = 20;
        handler.execute(player.asPlayer(), "rename", new String[]{"My", "Item"});
        assertEquals(1, this.fixture.items.displayNames.size());
        assertEquals("My Item", this.fixture.items.displayNames.get(0).name);
        assertSame(item, this.fixture.items.displayNames.get(0).item);
        assertEquals(Collections.singletonList(message("RENAME_DONE My Item")),
            player.messages());

        player.clearMessages();
        this.fixture.items.displayNames.clear();
        handler.execute(player.asPlayer(), "rename", new String[]{"bad", "ok"});
        assertEquals(1, this.fixture.items.displayNames.size());
        assertEquals(Collections.singletonList(message("RENAME_DONE bad ok")),
            player.messages());

        player.clearMessages();
        this.fixture.items.displayNames.clear();
        handler.execute(player.asPlayer(), "rename", new String[]{"ok", "BAD"});
        assertEquals(Collections.singletonList("PRENAME_BLACKLISTED_WORD"), player.messages());
        assertTrue(this.fixture.items.displayNames.isEmpty());

        player.clearMessages();
        handler.execute(player.asPlayer(), "rename", new String[]{"ok", "&cRed"});
        assertEquals(Collections.singletonList(message("RENAME_DONE ok §cRed")),
            player.messages());
    }

    @Test
    void repairHandAndAllFollowLegacyFilters() {
        RepairCommandHandler handler = new RepairCommandHandler(this.context());
        this.fixture.items.repairable.add(Material.DIAMOND_SWORD);
        this.fixture.items.repairable.add(Material.DIAMOND_PICKAXE);
        FakeBaseCommandsConsole console = new FakeBaseCommandsConsole();
        handler.execute(console.asConsole(), "repair", new String[]{"hand"});
        assertEquals(Collections.singletonList("PCOMMANDS_FOR_PLAYERS_ONLY"), console.messages());

        FakeBaseCommandsPlayer denied = this.join("Denied");
        handler.execute(denied.asPlayer(), "repair", new String[]{"hand"});
        assertEquals(Collections.singletonList("PNO_PERMISSION"), denied.messages());

        FakeBaseCommandsPlayer player = this.join("Player").permission("lazarus.repair");
        handler.execute(player.asPlayer(), "repair", new String[0]);
        assertEquals(Collections.singletonList("PREPAIR_USAGE"), player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "repair", new String[]{"other"});
        assertEquals(Collections.singletonList("PREPAIR_USAGE"), player.messages());

        player.clearMessages();
        handler.execute(player.asPlayer(), "repair", new String[]{"hand"});
        assertEquals(Collections.singletonList("PITEMS_NOT_HOLDING"), player.messages());

        player.clearMessages();
        TestBaseCommandsItem stone = new TestBaseCommandsItem(Material.STONE, 1, 12);
        player.hand = stone;
        handler.execute(player.asPlayer(), "fix", new String[]{"HAND", "ignored"});
        assertEquals(Collections.singletonList("PREPAIR_NOT_REPAIRABLE"), player.messages());
        assertEquals(12, stone.getDurability());

        player.clearMessages();
        TestBaseCommandsItem sword = new TestBaseCommandsItem(Material.DIAMOND_SWORD, 1, 50);
        this.fixture.items.itemNames.put(sword, "Sword");
        player.hand = sword;
        handler.execute(player.asPlayer(), "repair", new String[]{"hand"});
        assertEquals(0, sword.getDurability());
        assertEquals(Collections.singletonList(message("REPAIRED Sword")),
            player.messages());

        player.clearMessages();
        TestBaseCommandsItem damagedSword = new TestBaseCommandsItem(Material.DIAMOND_SWORD, 1, 20);
        TestBaseCommandsItem damagedPick = new TestBaseCommandsItem(Material.DIAMOND_PICKAXE, 1, 30);
        TestBaseCommandsItem damagedStone = new TestBaseCommandsItem(Material.STONE, 1, 40);
        TestBaseCommandsItem armor = new TestBaseCommandsItem(Material.STONE, 1, 60);
        TestBaseCommandsItem air = new TestBaseCommandsItem(Material.AIR, 1, 70);
        player.setContents(damagedSword, damagedPick, damagedStone, null, air);
        player.armor = new org.bukkit.inventory.ItemStack[]{armor, null, air, null};
        handler.execute(player.asPlayer(), "repair", new String[]{"all"});
        assertEquals(0, damagedSword.getDurability());
        assertEquals(0, damagedPick.getDurability());
        assertEquals(40, damagedStone.getDurability());
        assertEquals(0, armor.getDurability());
        assertEquals(70, air.getDurability());
        assertEquals(Collections.singletonList("PREPAIR_REPAIRED_ALL"), player.messages());
    }
}
