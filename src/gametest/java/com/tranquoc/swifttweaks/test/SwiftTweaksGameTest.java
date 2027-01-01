package com.tranquoc.swifttweaks.test;

import com.tranquoc.swifttweaks.Campfires;
import com.tranquoc.swifttweaks.CraftingTableEntity;
import com.tranquoc.swifttweaks.CraftingTables;
import com.tranquoc.swifttweaks.Experience;
import com.tranquoc.swifttweaks.Feature;
import com.tranquoc.swifttweaks.HandRefill;
import com.tranquoc.swifttweaks.Harvest;
import com.tranquoc.swifttweaks.Performance;
import com.tranquoc.swifttweaks.PortalSpread;
import com.tranquoc.swifttweaks.Saplings;
import com.tranquoc.swifttweaks.Travel;
import com.tranquoc.swifttweaks.Treasures;
import com.tranquoc.swifttweaks.TweaksConfig;
import java.util.List;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.TorchflowerCropBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

public class SwiftTweaksGameTest {
	private static int drops(GameTestHelper helper, Item item) {
		return helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(new BlockPos(3, 2, 3))).inflate(6.0)).stream()
				.map(ItemEntity::getItem).filter(s -> s.is(item)).mapToInt(ItemStack::getCount).sum();
	}

	@GameTest
	public void harvestReplants(GameTestHelper helper) {
		var player = helper.makeMockPlayer(GameType.SURVIVAL);
		BlockPos wheat = new BlockPos(2, 2, 2);
		helper.setBlock(wheat.below(), Blocks.FARMLAND);
		helper.setBlock(wheat, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, 7));
		int percent = TweaksConfig.harvestXpPercent;
		TweaksConfig.harvestXpPercent = 100;
		helper.assertTrue(Harvest.harvest(helper.getLevel(), player, helper.absolutePos(wheat)), "Ripe wheat is harvested");
		TweaksConfig.harvestXpPercent = percent;
		helper.assertEntityPresent(EntityTypes.EXPERIENCE_ORB);
		helper.assertBlockProperty(wheat, CropBlock.AGE, 0);
		helper.assertTrue(drops(helper, Items.WHEAT) == 1, "One wheat, got " + drops(helper, Items.WHEAT));
		helper.assertTrue(!Harvest.harvest(helper.getLevel(), player, helper.absolutePos(wheat)), "Young wheat is left alone");
		BlockPos wart = new BlockPos(4, 2, 2);
		helper.setBlock(wart.below(), Blocks.SOUL_SAND);
		helper.setBlock(wart, Blocks.NETHER_WART.defaultBlockState().setValue(NetherWartBlock.AGE, 3));
		helper.assertTrue(Harvest.harvest(helper.getLevel(), player, helper.absolutePos(wart)), "Ripe wart is harvested");
		helper.assertTrue(drops(helper, Items.NETHER_WART) >= 1 && drops(helper, Items.NETHER_WART) <= 3, "2-4 warts minus the one replanted");
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void campfireHealsFriendsAndRepelsMonsters(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos fire = new BlockPos(3, 2, 3);
		helper.setBlock(fire.below(), Blocks.STONE);
		helper.setBlock(fire, Blocks.CAMPFIRE);
		var cow = helper.spawnWithNoFreeWill(EntityTypes.COW, new BlockPos(5, 2, 3));
		var husk = helper.spawnWithNoFreeWill(EntityTypes.HUSK, new BlockPos(1, 2, 3));
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		player.setPos(helper.absoluteVec(new Vec3(4.5, 2, 4.5)));
		helper.runAfterDelay(2, () -> {
			Campfires.heal(level, helper.absolutePos(fire));
			helper.assertTrue(cow.hasEffect(MobEffects.REGENERATION), "Cow regenerates");
			helper.assertTrue(!husk.hasEffect(MobEffects.REGENERATION), "Monster does not");
			helper.assertTrue(Campfires.repels(level, helper.absolutePos(fire).offset(20, 0, 20)), "No spawns 20 blocks away");
			helper.assertTrue(!Campfires.repels(level, helper.absolutePos(fire).above(200)), "Far away is not covered");
			Blocks.CAMPFIRE.setPlacedBy(level, helper.absolutePos(fire), level.getBlockState(helper.absolutePos(fire)), player, ItemStack.EMPTY);
			helper.assertTrue(husk.isOnFire() && !cow.isOnFire(), "Placing one burns the monster only");
			level.setBlock(helper.absolutePos(fire), Blocks.CAMPFIRE.defaultBlockState().setValue(net.minecraft.world.level.block.CampfireBlock.LIT, false), 3);
			// lửa trại của bài khác không ở trong tầm 48 thì mới xét được; chỉ kiểm khối này đã tắt
			helper.succeed();
		});
	}

	private static Holder<Enchantment> enchantment(GameTestHelper helper, ResourceKey<Enchantment> key) {
		return helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
	}

	@GameTest
	public void enchantmentsShareAndAnvilIsCheap(GameTestHelper helper) {
		var sharpness = enchantment(helper, Enchantments.SHARPNESS);
		var smite = enchantment(helper, Enchantments.SMITE);
		helper.assertTrue(Enchantment.areCompatible(sharpness, smite), "Sharpness + Smite");
		helper.assertTrue(Enchantment.areCompatible(enchantment(helper, Enchantments.PROTECTION), enchantment(helper, Enchantments.FIRE_PROTECTION)), "Protections");
		helper.assertTrue(Enchantment.areCompatible(enchantment(helper, Enchantments.INFINITY), enchantment(helper, Enchantments.MENDING)), "Infinity + Mending");
		helper.assertTrue(!Enchantment.areCompatible(enchantment(helper, Enchantments.SILK_TOUCH), enchantment(helper, Enchantments.FORTUNE)), "Others stay exclusive");
		helper.assertTrue(!Enchantment.areCompatible(sharpness, enchantment(helper, Enchantments.DENSITY)), "Mace enchantments stay exclusive");

		var player = helper.makeMockPlayer(GameType.SURVIVAL);
		BlockPos at = helper.absolutePos(new BlockPos(2, 2, 2));
		helper.getLevel().setBlock(at, Blocks.ANVIL.defaultBlockState(), 3);
		AnvilMenu menu = new AnvilMenu(1, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), at));
		ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
		sword.enchant(smite, 5);
		sword.set(net.minecraft.core.component.DataComponents.REPAIR_COST, 63); // bình thường: Quá đắt!
		ItemStack second = new ItemStack(Items.DIAMOND_SWORD);
		second.enchant(sharpness, 5);
		menu.getSlot(0).set(sword);
		menu.getSlot(1).set(second);
		menu.createResult();
		helper.assertTrue(menu.getSlot(2).hasItem(), "Result even past 40 levels");
		int merge = menu.getCost();
		helper.assertTrue(merge >= 1 && merge <= 3, "1 to 3 levels, got " + merge);
		helper.assertTrue(!menu.getSlot(2).mayPickup(player), "Still needs levels");
		player.giveExperienceLevels(merge);
		helper.assertTrue(menu.getSlot(2).mayPickup(player), "Enough levels");
		ItemStack out = menu.getSlot(2).getItem();
		helper.assertTrue(out.getEnchantments().getLevel(sharpness) == 5 && out.getEnchantments().getLevel(smite) == 5, "Both kept: " + out.getEnchantments());
		menu.getSlot(2).onTake(player, out);
		helper.assertTrue(player.experienceLevel == 0, "Levels are spent, left " + player.experienceLevel);

		// Đổi tên, sửa món đã qua đe nhiều lần: vẫn 1 cấp.
		ItemStack worn = new ItemStack(Items.IRON_PICKAXE);
		worn.setDamageValue(200);
		worn.set(net.minecraft.core.component.DataComponents.REPAIR_COST, 1023);
		menu.getSlot(0).set(worn);
		menu.getSlot(1).set(new ItemStack(Items.IRON_INGOT, 4));
		menu.createResult();
		helper.assertTrue(menu.getSlot(2).hasItem() && menu.getCost() == 1, "Repair costs 1, got " + menu.getCost());
		menu.getSlot(1).set(ItemStack.EMPTY);
		menu.setItemName("Cuốc cũ");
		menu.createResult();
		helper.assertTrue(menu.getSlot(2).hasItem() && menu.getCost() == 1, "Rename costs 1, got " + menu.getCost());
		helper.succeed();
	}

	@GameTest
	public void ironMendsTheAnvil(GameTestHelper helper) {
		var player = helper.makeMockPlayer(GameType.SURVIVAL);
		BlockPos pos = new BlockPos(2, 2, 2);
		helper.setBlock(pos.below(), Blocks.STONE);
		helper.setBlock(pos, Blocks.DAMAGED_ANVIL);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_INGOT, 3));
		var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(helper.absolutePos(pos)), net.minecraft.core.Direction.UP, helper.absolutePos(pos), false);
		var use = net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.invoker();
		use.interact(player, helper.getLevel(), InteractionHand.MAIN_HAND, hit);
		helper.assertBlockPresent(Blocks.CHIPPED_ANVIL, pos);
		use.interact(player, helper.getLevel(), InteractionHand.MAIN_HAND, hit);
		helper.assertBlockPresent(Blocks.ANVIL, pos);
		use.interact(player, helper.getLevel(), InteractionHand.MAIN_HAND, hit);
		helper.assertTrue(player.getMainHandItem().getCount() == 1, "Two ingots used, none wasted on a good anvil");
		helper.succeed();
	}

	@GameTest
	public void netherGoldIsRaw(GameTestHelper helper) {
		var level = helper.getLevel();
		BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
		List<ItemStack> drops = Block.getDrops(Blocks.NETHER_GOLD_ORE.defaultBlockState(), level, pos, null, null, new ItemStack(Items.IRON_PICKAXE));
		helper.assertTrue(drops.size() == 1 && drops.get(0).is(Items.RAW_GOLD), "Raw gold, got " + drops);
		ItemStack silk = new ItemStack(Items.IRON_PICKAXE);
		silk.enchant(enchantment(helper, Enchantments.SILK_TOUCH), 1);
		drops = Block.getDrops(Blocks.NETHER_GOLD_ORE.defaultBlockState(), level, pos, null, null, silk);
		helper.assertTrue(drops.size() == 1 && drops.get(0).is(Items.NETHER_GOLD_ORE), "Silk touch keeps the ore, got " + drops);
		drops = Block.getDrops(Blocks.GOLD_ORE.defaultBlockState(), level, pos, null, null, new ItemStack(Items.IRON_PICKAXE));
		helper.assertTrue(drops.get(0).is(Items.RAW_GOLD) && drops.get(0).getCount() == 1, "Other ores unchanged");
		helper.succeed();
	}

	@GameTest(maxTicks = 100)
	public void mobsDropEverything(GameTestHelper helper) {
		boolean before = TweaksConfig.isEnabled(Feature.ALL_MOB_LOOT);
		TweaksConfig.set(Feature.ALL_MOB_LOOT, true);
		var player = helper.makeMockServerPlayerInLevel();
		// Cả đàn chết trong một nhịp: đồ thêm được chia ra vài nhịp, nhưng không con nào bị thiếu.
		int herd = 30;
		for (int i = 0; i < herd; i++) {
			var witherSkeleton = helper.spawnWithNoFreeWill(EntityTypes.WITHER_SKELETON, new BlockPos(3, 2, 3));
			witherSkeleton.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 1000.0F);
		}
		TweaksConfig.set(Feature.ALL_MOB_LOOT, before);
		helper.runAfterDelay(80, () -> {
			for (Item item : List.of(Items.COAL, Items.BONE)) {
				helper.assertTrue(drops(helper, item) >= herd, "Each drops " + item + ", got " + drops(helper, item));
			}
			// Đầu lâu 2,5% mỗi lần bốc: 99,95% mỗi con rơi đúng một cái.
			int skulls = drops(helper, Items.WITHER_SKELETON_SKULL);
			helper.assertTrue(skulls >= herd - 1 && skulls <= herd, "One skull each, got " + skulls);
			helper.succeed();
		});
	}

	@GameTest(maxTicks = 60)
	public void chickensLayOnlyWhenBred(GameTestHelper helper) {
		var level = helper.getLevel();
		var hen = helper.spawn(EntityTypes.CHICKEN, new BlockPos(3, 2, 3));
		var mate = helper.spawn(EntityTypes.CHICKEN, new BlockPos(3, 2, 4));
		hen.eggTime = 3;
		helper.runAfterDelay(20, () -> {
			helper.assertTrue(drops(helper, Items.EGG) == 0, "No random egg");
			hen.spawnChildFromBreeding(level, mate);
			int eggs = drops(helper, Items.EGG) + drops(helper, Items.BROWN_EGG) + drops(helper, Items.BLUE_EGG);
			helper.assertTrue(eggs >= 1 && eggs <= 2, "Breeding gives 1-2 eggs, got " + eggs);
			helper.assertTrue(level.getEntitiesOfClass(net.minecraft.world.entity.animal.chicken.Chicken.class, hen.getBoundingBox().inflate(3.0)).stream()
					.anyMatch(net.minecraft.world.entity.animal.chicken.Chicken::isBaby), "And a chick");
			helper.succeed();
		});
	}

	@GameTest
	public void portalSpreadsOverSoilOnly(GameTestHelper helper) {
		var level = helper.getLevel();
		BlockPos base = helper.absolutePos(new BlockPos(3, 60, 3));
		for (BlockPos p : BlockPos.betweenClosed(base.offset(-12, -5, -12), base.offset(12, 3, 12))) {
			level.setBlock(p, (p.getX() < base.getX() ? Blocks.DIRT : Blocks.COBBLESTONE).defaultBlockState(), 2);
		}
		for (int i = 0; i < 400; i++) {
			PortalSpread.tick(level, base, level.getRandom());
		}
		long changed = BlockPos.betweenClosedStream(base.offset(-12, -5, -12), base.offset(12, 3, 12)).filter(p -> level.getBlockState(p).is(Blocks.NETHERRACK)).count();
		long stone = BlockPos.betweenClosedStream(base.offset(0, -5, -12), base.offset(12, 3, 12)).filter(p -> !level.getBlockState(p).is(Blocks.COBBLESTONE)).count();
		helper.assertTrue(changed > 200 && stone == 0, "Soil turned " + changed + ", cobblestone touched " + stone);
		helper.succeed();
	}

	// Tắt mục nào thì mục đó thôi hẳn.
	@GameTest
	public void switchesWork(GameTestHelper helper) {
		TweaksConfig.set(Feature.RAW_NETHER_GOLD, false);
		var drops = Block.getDrops(Blocks.NETHER_GOLD_ORE.defaultBlockState(), helper.getLevel(), helper.absolutePos(BlockPos.ZERO), null, null, new ItemStack(Items.IRON_PICKAXE));
		TweaksConfig.set(Feature.RAW_NETHER_GOLD, true);
		helper.assertTrue(drops.stream().allMatch(s -> s.is(Items.GOLD_NUGGET)), "Vanilla nuggets when off, got " + drops);
		helper.succeed();
	}

	private static BlockHitResult hit(BlockPos pos) {
		return new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
	}

	@GameTest
	public void laddersExtendDown(GameTestHelper helper) {
		var player = helper.makeMockPlayer(GameType.SURVIVAL);
		for (int y = 1; y <= 5; y++) {
			helper.setBlock(new BlockPos(3, y, 4), Blocks.STONE);
		}
		BlockPos top = new BlockPos(3, 5, 3);
		helper.setBlock(top, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.LADDER, 3));
		for (int i = 0; i < 3; i++) {
			UseBlockCallback.EVENT.invoker().interact(player, helper.getLevel(), InteractionHand.MAIN_HAND, hit(helper.absolutePos(top)));
		}
		helper.assertBlockPresent(Blocks.LADDER, new BlockPos(3, 4, 3));
		helper.assertBlockPresent(Blocks.LADDER, new BlockPos(3, 2, 3));
		helper.assertTrue(player.getMainHandItem().isEmpty(), "Three ladders used");
		helper.succeed();
	}

	@GameTest
	public void farmlandSurvivesJumping(GameTestHelper helper) {
		BlockPos field = new BlockPos(2, 2, 2);
		helper.setBlock(field, Blocks.FARMLAND);
		var cow = helper.spawnWithNoFreeWill(EntityTypes.COW, field.above());
		BlockPos at = helper.absolutePos(field);
		var state = helper.getLevel().getBlockState(at);
		for (int i = 0; i < 20; i++) {
			state.getBlock().fallOn(helper.getLevel(), state, at, cow, 8.0);
		}
		helper.assertBlockPresent(Blocks.FARMLAND, field);
		helper.succeed();
	}

	@GameTest(maxTicks = 200)
	public void doorsPairAndItemsMerge(GameTestHelper helper) {
		var player = helper.makeMockPlayer(GameType.SURVIVAL);
		BlockPos left = new BlockPos(2, 2, 2);
		BlockPos right = left.east(); // cửa quay mặt về Bắc: cánh bản lề trái ở phía Tây
		for (BlockPos pos : List.of(left, right)) {
			helper.setBlock(pos.below(), Blocks.STONE);
			var door = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH).setValue(DoorBlock.HINGE, pos == left ? DoorHingeSide.LEFT : DoorHingeSide.RIGHT);
			helper.getLevel().setBlock(helper.absolutePos(pos), door, 2 | 16);
			helper.getLevel().setBlock(helper.absolutePos(pos.above()), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2 | 16);
		}
		BlockPos at = helper.absolutePos(left);
		helper.getLevel().getBlockState(at).useWithoutItem(helper.getLevel(), player, hit(at));
		helper.assertBlockProperty(left, DoorBlock.OPEN, true);
		helper.assertBlockProperty(right, DoorBlock.OPEN, true);
		helper.getLevel().getBlockState(at).useWithoutItem(helper.getLevel(), player, hit(at));
		helper.assertBlockProperty(right, DoorBlock.OPEN, false);

		helper.setBlock(new BlockPos(5, 1, 5), Blocks.STONE);
		helper.setBlock(new BlockPos(6, 1, 5), Blocks.STONE);
		helper.spawnItem(Items.IRON_INGOT, 5.2F, 2.0F, 5.5F);
		helper.spawnItem(Items.IRON_INGOT, 6.3F, 2.0F, 5.5F);
		helper.succeedWhen(() -> helper.assertTrue(helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(helper.absolutePos(new BlockPos(5, 2, 5))).inflate(2.0), e -> e.getItem().is(Items.IRON_INGOT)).size() == 1, "Merged into one stack"));
	}

	@GameTest
	public void saplingTakesRootOnce(GameTestHelper helper) {
		for (int x = 1; x <= 6; x++) {
			for (int z = 1; z <= 6; z++) {
				helper.setBlock(new BlockPos(x, 1, z), Blocks.GRASS_BLOCK);
			}
		}
		var a = helper.spawnItem(Items.OAK_SAPLING, 2.5F, 2.0F, 2.5F);
		var b = helper.spawnItem(Items.BIRCH_SAPLING, 3.5F, 2.0F, 3.5F);
		helper.runAfterDelay(10, () -> {
			Saplings.settle(a, 100);
			helper.assertBlockPresent(Blocks.AIR, new BlockPos(2, 2, 2));
			Saplings.settle(a, 620);
			helper.assertBlockPresent(Blocks.OAK_SAPLING, new BlockPos(2, 2, 2));
			helper.assertTrue(a.isRemoved(), "Item used up");
			Saplings.settle(b, 620);
			helper.assertBlockPresent(Blocks.AIR, new BlockPos(3, 2, 3));
			helper.succeed();
		});
	}

	@GameTest
	public void experienceGoesIntoBottles(GameTestHelper helper) {
		var player = helper.makeMockPlayer(GameType.SURVIVAL);
		BlockPos table = new BlockPos(2, 2, 2);
		helper.setBlock(table, Blocks.ENCHANTING_TABLE);
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE, 20));
		player.giveExperiencePoints(1000);
		int before = Experience.points(player);
		helper.assertTrue(Math.abs(before - 1000) <= 1, "Points add up: " + before);
		player.setShiftKeyDown(true);
		UseBlockCallback.EVENT.invoker().interact(player, helper.getLevel(), InteractionHand.MAIN_HAND, hit(helper.absolutePos(table)));
		int after = Experience.points(player);
		helper.assertTrue(player.getInventory().countItem(Items.EXPERIENCE_BOTTLE) == 20, "20 bottles");
		helper.assertTrue(Math.abs(before - after - 20 * Experience.COST) <= 2, "Paid " + (before - after));
		helper.succeed();
	}

	@GameTest
	public void playerPerks(GameTestHelper helper) {
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		BlockPos ground = new BlockPos(3, 1, 3);
		helper.setBlock(ground, Blocks.STONE);
		player.setPos(helper.absoluteVec(new Vec3(3.5, 2, 3.5)));
		player.setOnGround(true);
		Travel.tick(player);
		double normal = player.getAttributeValue(Attributes.MOVEMENT_SPEED);

		// Vật tổ ở hư không
		player.setPos(player.getX(), helper.getLevel().getMinY() - 70, player.getZ());
		player.setOnGround(false);
		helper.assertTrue(!Travel.rescue(player), "Nothing in hand, no rescue");
		player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
		helper.assertTrue(Travel.rescue(player) && player.getOffhandItem().isEmpty(), "Totem spent");
		helper.assertTrue(player.blockPosition().equals(helper.absolutePos(ground.above())), "Back on safe ground: " + player.blockPosition());

		// Đường mòn
		helper.setBlock(ground, Blocks.DIRT_PATH);
		player.setOnGround(true);
		Travel.tick(player);
		helper.assertTrue(Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) / normal - 1.2) < 0.001, "Path is 20% faster");
		helper.setBlock(ground, Blocks.STONE);
		Travel.tick(player);
		helper.assertTrue(player.getAttributeValue(Attributes.MOVEMENT_SPEED) == normal, "Back to normal");

		// Ngủ
		player.setHealth(3.0F);
		player.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
		player.addEffect(new MobEffectInstance(MobEffects.SPEED, 200));
		Travel.rest(player);
		helper.assertTrue(player.getHealth() == player.getMaxHealth() && !player.hasEffect(MobEffects.POISON) && player.hasEffect(MobEffects.SPEED), "Rested");

		// Tự lấy đồ thay
		var inventory = player.getInventory();
		inventory.clearContent();
		inventory.setItem(inventory.getSelectedSlot(), new ItemStack(Items.BREAD));
		inventory.setItem(20, new ItemStack(Items.BREAD, 7));
		HandRefill.tick(player);
		inventory.setItem(inventory.getSelectedSlot(), ItemStack.EMPTY);
		HandRefill.tick(player);
		helper.assertTrue(player.getMainHandItem().isEmpty(), "Dropped, not used: no refill");
		inventory.setItem(inventory.getSelectedSlot(), new ItemStack(Items.BREAD));
		HandRefill.tick(player);
		player.awardStat(Stats.ITEM_USED.get(Items.BREAD));
		inventory.setItem(inventory.getSelectedSlot(), ItemStack.EMPTY);
		HandRefill.tick(player);
		helper.assertTrue(player.getMainHandItem().is(Items.BREAD) && player.getMainHandItem().getCount() == 7 && inventory.getItem(20).isEmpty(), "Eaten: refilled");
		player.discard();
		helper.succeed();
	}

	@GameTest
	public void farMobsRest(GameTestHelper helper) {
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		var cow = helper.spawn(EntityTypes.COW, new BlockPos(3, 2, 3));
		var villager = helper.spawn(EntityTypes.VILLAGER, new BlockPos(5, 2, 5));
		player.setPos(cow.position().add(5, 0, 0));
		helper.assertTrue(rested(cow) == 0, "Near mobs think every tick");
		player.setPos(cow.position().add(0, 200, 0));
		int far = helper.getLevel().players().stream().anyMatch(p -> p != player && p.distanceTo(cow) < 48) ? -1 : rested(cow);
		helper.assertTrue(far == 6 || far == -1, "Far mobs skip 6 of 8 ticks, got " + far);
		helper.assertTrue(rested(villager) == 0, "Villagers are left alone");
		player.discard();
		helper.succeed();
	}

	private static int rested(Mob mob) {
		int skipped = 0;
		int tick = mob.tickCount;
		for (int i = 0; i < 8; i++) {
			mob.tickCount = tick + i;
			skipped += Performance.skipThinking(mob) ? 1 : 0;
		}
		mob.tickCount = tick;
		return skipped;
	}

	// Nhịp dựng giao diện: 60 khung hình thì dựng khoảng một nửa, máy chậm hơn nhịp thì khung nào cũng dựng.
	@GameTest
	public void hudPace(GameTestHelper helper) {
		helper.assertTrue(Math.abs(rebuilt(60, 30, true) - 300) < 12, "60 khung hình: " + rebuilt(60, 30, true));
		helper.assertTrue(Math.abs(rebuilt(45, 30, true) - 300) < 12, "45 khung hình: " + rebuilt(45, 30, true));
		helper.assertTrue(rebuilt(25, 30, true) == 250, "Máy chậm mà vẫn bỏ khung");
		helper.assertTrue(rebuilt(60, 30, false) == 600, "Không có bản cũ thì phải dựng");
		// Vừa đóng một màn hình mở lâu: giao diện không được đứng hình quá một nhịp.
		var pace = new com.tranquoc.swifttweaks.client.HudPace();
		long now = 1_000_000_000L;
		for (int i = 0; i < 600; i++, now += 16_000_000L) {
			pace.reuse(now, 30, false);
		}
		helper.assertTrue(!pace.reuse(now + 34_000_000L, 30, true), "Giao diện đứng hình sau khi đóng màn hình");
		helper.succeed();
	}

	private static int rebuilt(int fps, int rate, boolean steady) {
		var pace = new com.tranquoc.swifttweaks.client.HudPace();
		int count = 0;
		for (int frame = 0; frame < fps * 10; frame++) {
			if (!pace.reuse(1_000_000_000L + frame * 1_000_000_000L / fps, rate, steady && frame > 0)) {
				count++;
			}
		}
		return count;
	}

	private static ItemEntity treasure(GameTestHelper helper, Vec3 at, int count) {
		ItemStack head = new ItemStack(Items.PLAYER_HEAD, count);
		CompoundTag tag = new CompoundTag();
		tag.putBoolean("treasure", true);
		head.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
		ItemEntity item = new ItemEntity(helper.getLevel(), at.x, at.y, at.z, head, 0, 0, 0);
		item.setNeverPickUp();
		helper.getLevel().addFreshEntity(item);
		return item;
	}

	private static ArmorStand shell(GameTestHelper helper, BlockPos pos) {
		ArmorStand stand = helper.spawn(EntityTypes.ARMOR_STAND, pos);
		stand.addTag("mt.marker");
		Treasures.watch(stand);
		return stand;
	}

	// Kho báu của Mine Treasure rơi cùng một ô thì mỗi cái ra một ô riêng; bị xếp chồng thì tách ra.
	@GameTest(maxTicks = 100)
	public void treasuresGetTheirOwnBlock(GameTestHelper helper) {
		Treasures.listen();
		for (int x = 0; x < 7; x++) {
			for (int z = 0; z < 7; z++) {
				helper.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
			}
		}
		Vec3 at = Vec3.atCenterOf(helper.absolutePos(new BlockPos(3, 2, 3)));
		ItemEntity first = treasure(helper, at, 1);
		ItemEntity second = treasure(helper, at, 2);
		helper.assertTrue(first.position().equals(at), "The first one stays where it dropped");
		helper.assertTrue(!second.blockPosition().equals(first.blockPosition()), "The second one moves away");
		helper.assertTrue(second.getItem().getCount() == 1, "A stack is split");
		// Vỏ rương kẹt từ trước (không có điểm mt.plot) thì được dọn, vỏ đang dùng thì giữ.
		var scores = helper.getLevel().getScoreboard();
		var plot = scores.getObjective("mt.plot");
		if (plot == null) {
			plot = scores.addObjective("mt.plot", ObjectiveCriteria.DUMMY, Component.literal("mt.plot"), ObjectiveCriteria.RenderType.INTEGER, false, null);
		}
		ArmorStand stuck = shell(helper, new BlockPos(1, 2, 1));
		ArmorStand used = shell(helper, new BlockPos(5, 2, 5));
		scores.getOrCreatePlayerScore(used, plot).set(0);
		helper.runAfterDelay(2, () -> {
			long cells = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(first.blockPosition()).inflate(3)).stream()
					.filter(item -> item.getItem().is(Items.PLAYER_HEAD)).map(ItemEntity::blockPosition).distinct().count();
			helper.assertTrue(cells == 3, "Three treasures, three blocks, got " + cells);
		});
		helper.runAfterDelay(50, () -> {
			helper.assertTrue(stuck.isRemoved(), "The stuck shell is cleaned up");
			helper.assertTrue(!used.isRemoved(), "The shell in use stays");
			helper.succeed();
		});
	}

	private static net.minecraft.world.item.trading.MerchantOffers offers(GameTestHelper helper, String region, String job, int level) {
		var villager = helper.spawn(EntityTypes.VILLAGER, new BlockPos(3, 2, 3));
		var access = helper.getLevel().registryAccess();
		villager.setVillagerData(new net.minecraft.world.entity.npc.villager.VillagerData(
				access.lookupOrThrow(Registries.VILLAGER_TYPE).getOrThrow(ResourceKey.create(Registries.VILLAGER_TYPE, net.minecraft.resources.Identifier.withDefaultNamespace(region))),
				access.lookupOrThrow(Registries.VILLAGER_PROFESSION).getOrThrow(ResourceKey.create(Registries.VILLAGER_PROFESSION, net.minecraft.resources.Identifier.withDefaultNamespace(job))), level));
		var offers = villager.getOffers();
		villager.discard();
		return offers;
	}

	// Máy chủ thử bật cả gói giao dịch thử nghiệm của game, nên chỉ xét phần của mod này: bậc thầy luôn có đặc sản cấp cao nhất,
	// và mọi phù phép dân làng bán được trước đây vẫn có vùng bán.
	@GameTest(maxTicks = 200)
	public void librariansSellRegionalBooks(GameTestHelper helper) {
		var specials = java.util.Map.of("desert", "efficiency 5", "jungle", "unbreaking 3", "plains", "protection 4", "savanna", "sharpness 5", "snow", "silk_touch 1", "swamp", "mending 1", "taiga", "fortune 3");
		var everything = new java.util.TreeSet<String>();
		specials.forEach((region, special) -> {
			for (int round = 0; round < 80; round++) {
				for (int level = 1; level <= 5; level++) {
					for (var offer : offers(helper, region, "librarian", level)) {
						offer.getResult().getOrDefault(DataComponents.STORED_ENCHANTMENTS, net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY).entrySet()
								.forEach(e -> everything.add(e.getKey().unwrapKey().orElseThrow().identifier().getPath() + " " + e.getIntValue()));
					}
				}
			}
			helper.assertTrue(everything.contains(special), "Không vùng nào bán " + special);
		});
		for (var enchantment : helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(net.minecraft.tags.EnchantmentTags.TRADEABLE)) {
			String name = enchantment.unwrapKey().orElseThrow().identifier().getPath();
			helper.assertTrue(everything.stream().anyMatch(sold -> sold.startsWith(name + " ")), "Không còn ai bán " + name);
		}
		helper.succeed();
	}

	// Mỗi ô 10x10 chunk có quần xã cần tìm thì đúng một chỗ đặt; quần xã không có thì không đặt.
	@GameTest
	public void villagesOnePerArea(GameTestHelper helper) {
		var level = helper.getLevel();
		var state = level.getChunkSource().getGeneratorState();
		String biome = level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes().iterator().next().unwrapKey().orElseThrow().identifier().toString();
		for (String wanted : java.util.List.of(biome, "minecraft:end_barrens")) {
			var json = com.google.gson.JsonParser.parseString("{type:'swifttweaks:one_per_area',spacing:10,separation:2,salt:5,biomes:'" + wanted + "'}");
			var placement = net.minecraft.world.level.levelgen.structure.placement.StructurePlacement.CODEC
					.parse(level.registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE), json).getOrThrow();
			int found = 0;
			for (int x = 0; x < 30; x++) {
				for (int z = 0; z < 30; z++) {
					found += placement.isStructureChunk(state, x, z) ? 1 : 0;
				}
			}
			int expected = wanted.equals(biome) ? 9 : 0;
			helper.assertTrue(found == expected, wanted + ": " + found + " chỗ, cần " + expected);
		}
		helper.succeed();
	}

	// Sát lửa trại là vùng an toàn: quái không nhắm vào người ở trong, trừ khi bị chính người đó đánh; quái có tên thì để yên.
	@GameTest(maxTicks = 100)
	public void campfireShelters(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos fire = new BlockPos(3, 2, 3);
		helper.setBlock(fire.below(), Blocks.STONE);
		helper.setBlock(fire, Blocks.CAMPFIRE);
		var husk = helper.spawnWithNoFreeWill(EntityTypes.HUSK, new BlockPos(5, 2, 3));
		var pet = helper.spawnWithNoFreeWill(EntityTypes.HUSK, new BlockPos(1, 2, 3));
		pet.setCustomName(net.minecraft.network.chat.Component.literal("Pet"));
		var cow = helper.spawnWithNoFreeWill(EntityTypes.COW, new BlockPos(3, 2, 5));
		var villager = helper.spawnWithNoFreeWill(EntityTypes.VILLAGER, new BlockPos(4, 2, 5)); // người chơi giả của game ở Sáng tạo, quái không nhắm
		var player = helper.makeMockServerPlayerInLevel();
		player.setGameMode(GameType.SURVIVAL);
		player.setPos(helper.absoluteVec(new Vec3(4.5, 2, 4.5)));
		helper.runAfterDelay(2, () -> {
			husk.setTarget(villager);
			helper.assertTrue(husk.getTarget() == null, "Villager by the fire is not a target");
			Campfires.driveOut(level, helper.absolutePos(fire));
			helper.assertTrue(husk.isOnFire() && !cow.isOnFire() && !pet.isOnFire(), "Only the wild monster burns");
			husk.setLastHurtByMob(villager);
			husk.setTarget(villager);
			helper.assertTrue(husk.getTarget() == villager, "Fights back when hit");
			husk.setLastHurtByMob(null);
			helper.assertTrue(husk.getTarget() == null, "Sheltered again");
			level.setBlock(helper.absolutePos(fire), Blocks.CAMPFIRE.defaultBlockState().setValue(net.minecraft.world.level.block.CampfireBlock.LIT, false), 3);
			if (!Campfires.repels(level, helper.absolutePos(fire))) { // bài bên cạnh cũng có lửa trại thì không xét được
				helper.assertTrue(husk.getTarget() == villager, "A cold campfire shelters nobody");
			}
			player.discard();
			helper.succeed();
		});
	}

	private static GrindstoneMenu grindstone(GameTestHelper helper, Player player) {
		BlockPos at = helper.absolutePos(new BlockPos(2, 2, 2));
		helper.getLevel().setBlock(at, Blocks.GRINDSTONE.defaultBlockState(), 3);
		player.setPos(at.getX() + 0.5, at.getY(), at.getZ() + 1.5);
		return new GrindstoneMenu(1, player.getInventory(), ContainerLevelAccess.create(helper.getLevel(), at));
	}

	private static int level(GameTestHelper helper, ItemStack stack, ResourceKey<Enchantment> key) {
		return EnchantmentHelper.getEnchantmentsForCrafting(stack).getLevel(enchantment(helper, key));
	}

	@GameTest
	public void grindstoneMovesEnchantmentsToBook(GameTestHelper helper) {
		var player = helper.makeMockPlayer(GameType.SURVIVAL);
		GrindstoneMenu menu = grindstone(helper, player);
		ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
		sword.setDamageValue(100);
		sword.enchant(enchantment(helper, Enchantments.SHARPNESS), 5);
		sword.enchant(enchantment(helper, Enchantments.UNBREAKING), 3);
		sword.enchant(enchantment(helper, Enchantments.VANISHING_CURSE), 1);
		helper.assertTrue(menu.getSlot(1).mayPlace(new ItemStack(Items.BOOK)) && !menu.getSlot(1).mayPlace(new ItemStack(Items.PAPER)), "Books fit, paper does not");
		menu.getSlot(0).set(sword);
		menu.getSlot(1).set(new ItemStack(Items.BOOK, 5));
		ItemStack book = menu.getSlot(2).getItem();
		helper.assertTrue(book.is(Items.ENCHANTED_BOOK) && level(helper, book, Enchantments.SHARPNESS) == 5 && level(helper, book, Enchantments.UNBREAKING) == 3
				&& level(helper, book, Enchantments.VANISHING_CURSE) == 0, "Book holds both, not the curse: " + book);
		helper.assertTrue(!menu.getSlot(2).mayPickup(player), "Needs two levels");
		menu.clicked(2, 0, ContainerInput.QUICK_MOVE, player);
		helper.assertTrue(!player.getInventory().contains(new ItemStack(Items.ENCHANTED_BOOK)) && menu.getSlot(2).hasItem(), "Shift click does not get around it");
		player.giveExperienceLevels(2);
		menu.clicked(2, 0, ContainerInput.PICKUP, player);
		helper.assertTrue(menu.getCarried().is(Items.ENCHANTED_BOOK) && player.experienceLevel == 0, "Took the book for two levels");
		ItemStack left = menu.getSlot(0).getItem();
		helper.assertTrue(left.is(Items.DIAMOND_SWORD) && left.getDamageValue() == 100 && level(helper, left, Enchantments.SHARPNESS) == 0
				&& level(helper, left, Enchantments.VANISHING_CURSE) == 1, "Sword stays, still cursed: " + left);
		helper.assertTrue(menu.getSlot(1).getItem().getCount() == 4 && !menu.getSlot(2).hasItem(), "One book used, nothing more to do");

		// Tách sách: thứ tự hai ô ngược lại cũng được.
		menu.setCarried(ItemStack.EMPTY);
		menu.getSlot(1).set(book.copy());
		menu.getSlot(0).set(new ItemStack(Items.BOOK, 3));
		player.giveExperienceLevels(1);
		ItemStack one = menu.getSlot(2).getItem().copy();
		menu.clicked(2, 0, ContainerInput.QUICK_MOVE, player);
		ItemStack other = menu.getSlot(1).getItem();
		helper.assertTrue(EnchantmentHelper.getEnchantmentsForCrafting(one).size() == 1 && EnchantmentHelper.getEnchantmentsForCrafting(other).size() == 1
				&& level(helper, one, Enchantments.SHARPNESS) + level(helper, other, Enchantments.SHARPNESS) == 5
				&& level(helper, one, Enchantments.UNBREAKING) + level(helper, other, Enchantments.UNBREAKING) == 3, "Two books with one each: " + one + other);
		helper.assertTrue(menu.getSlot(0).getItem().getCount() == 2 && !menu.getSlot(2).hasItem() && player.experienceLevel == 0, "One blank book and one level used");
		helper.succeed();
	}

	@GameTest
	public void grindstoneRemovesCurses(GameTestHelper helper) {
		var player = helper.makeMockPlayer(GameType.SURVIVAL);
		GrindstoneMenu menu = grindstone(helper, player);
		ItemStack boots = new ItemStack(Items.IRON_BOOTS);
		boots.enchant(enchantment(helper, Enchantments.PROTECTION), 4);
		boots.enchant(enchantment(helper, Enchantments.BINDING_CURSE), 1);
		boots.enchant(enchantment(helper, Enchantments.VANISHING_CURSE), 1);
		menu.getSlot(0).set(boots.copy());
		menu.getSlot(1).set(new ItemStack(Items.AMETHYST_SHARD, 2));
		player.giveExperienceLevels(5);
		menu.clicked(2, 0, ContainerInput.PICKUP, player);
		ItemStack clean = menu.getCarried();
		helper.assertTrue(clean.is(Items.IRON_BOOTS) && EnchantmentHelper.getEnchantmentsForCrafting(clean).size() == 1 && level(helper, clean, Enchantments.PROTECTION) == 4, "Only the curses are gone: " + clean);
		helper.assertTrue(menu.getSlot(0).getItem().isEmpty() && menu.getSlot(1).getItem().getCount() == 1 && player.experienceLevel == 3, "One shard, two levels");
		menu.getSlot(0).set(clean);
		helper.assertTrue(!menu.getSlot(2).hasItem(), "Nothing to do without a curse");

		// Mài thường của game vẫn như cũ.
		menu.getSlot(1).set(ItemStack.EMPTY);
		menu.getSlot(0).set(boots.copy());
		helper.assertTrue(level(helper, menu.getSlot(2).getItem(), Enchantments.PROTECTION) == 0 && level(helper, menu.getSlot(2).getItem(), Enchantments.BINDING_CURSE) == 1, "Plain grinding is unchanged");

		// Đang mặc.
		player.setItemSlot(EquipmentSlot.FEET, boots.copy());
		player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.AMETHYST_SHARD, 2));
		BlockPos at = helper.absolutePos(new BlockPos(2, 2, 2));
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false);
		player.setShiftKeyDown(true);
		UseBlockCallback.EVENT.invoker().interact(player, helper.getLevel(), InteractionHand.MAIN_HAND, hit);
		ItemStack worn = player.getItemBySlot(EquipmentSlot.FEET);
		helper.assertTrue(level(helper, worn, Enchantments.BINDING_CURSE) == 0 && level(helper, worn, Enchantments.PROTECTION) == 4, "Worn boots are freed: " + worn);
		helper.assertTrue(player.getMainHandItem().getCount() == 1 && player.experienceLevel == 1, "Shard and levels used");
		helper.assertTrue(UseBlockCallback.EVENT.invoker().interact(player, helper.getLevel(), InteractionHand.MAIN_HAND, hit) == InteractionResult.PASS && player.getMainHandItem().getCount() == 1, "Nothing cursed left");
		helper.succeed();
	}

	// Bảng phần thưởng rương quần xã mới chỉ nạp khi có Mine Treasure nên đọc thẳng từ mod: vật phẩm nào sai tên là bắt được.
	@GameTest
	public void newTreasureTablesParse(GameTestHelper helper) throws Exception {
		var ops = helper.getLevel().registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE);
		boolean ice = net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(net.minecraft.resources.Identifier.withDefaultNamespace("ice_crystal"));
		for (var place : com.tranquoc.swifttweaks.NewTreasures.Place.values()) {
			boolean onlyIce = place == com.tranquoc.swifttweaks.NewTreasures.Place.ICE_CAVES;
			if (onlyIce && !ice) {
				continue;
			}
			for (String tier : new String[] {"common", "rare", "epic", "legendary"}) {
				String path = "/resourcepacks/" + (onlyIce ? "treasures_ice" : "treasures") + "/data/swifttweaks/loot_table/treasure/" + place.id + "/" + tier + ".json";
				try (var in = com.tranquoc.swifttweaks.NewTreasures.class.getResourceAsStream(path)) {
					helper.assertTrue(in != null, "Missing " + path);
					var json = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
					// Bùa chung của Mine Treasure và đồ riêng không có mặt khi chạy kiểm thử.
					json.getAsJsonObject().getAsJsonArray("pools").forEach(pool -> {
						var entries = new com.google.gson.JsonArray();
						pool.getAsJsonObject().getAsJsonArray("entries").forEach(entry -> {
							if (!entry.getAsJsonObject().get("type").getAsString().equals("minecraft:loot_table")) {
								entries.add(entry);
							}
						});
						pool.getAsJsonObject().add("entries", entries);
					});
					var parsed = net.minecraft.world.level.storage.loot.LootTable.DIRECT_CODEC.parse(ops, json);
					helper.assertTrue(parsed.isSuccess(), path + ": " + parsed.error().map(Object::toString).orElse(""));
				}
			}
		}
		helper.succeed();
	}

	@GameTest(maxTicks = 80)
	public void experienceOrbsMerge(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		Vec3 at = Vec3.atCenterOf(helper.absolutePos(new BlockPos(3, 2, 3)));
		for (int value : new int[] {1, 3, 7, 17, 37}) {
			level.addFreshEntity(new ExperienceOrb(level, at.x + value * 0.01, at.y, at.z, value));
		}
		ExperienceOrb.award(level, at, 100);
		helper.runAfterDelay(50, () -> {
			List<ExperienceOrb> orbs = level.getEntitiesOfClass(ExperienceOrb.class, new AABB(helper.absolutePos(new BlockPos(3, 2, 3))).inflate(4.0));
			helper.assertValueEqual(orbs.size(), 1, Component.literal("one orb left"));
			helper.assertValueEqual(orbs.getFirst().getValue(), 165, Component.literal("no experience lost"));
			orbs.getFirst().discard();
			helper.succeed();
		});
	}

	@GameTest
	public void torchflowersGlow(GameTestHelper helper) {
		helper.assertValueEqual(Blocks.TORCHFLOWER.defaultBlockState().getLightEmission(), 12, Component.literal("torchflower light"));
		helper.assertValueEqual(Blocks.POTTED_TORCHFLOWER.defaultBlockState().getLightEmission(), 14, Component.literal("potted light"));
		helper.assertValueEqual(Blocks.TORCHFLOWER_CROP.defaultBlockState().getLightEmission(), 3, Component.literal("seedling light"));
		helper.assertValueEqual(Blocks.TORCHFLOWER_CROP.defaultBlockState().setValue(TorchflowerCropBlock.AGE, 1).getLightEmission(), 7, Component.literal("crop light"));
		BlockPos pos = new BlockPos(3, 2, 3);
		helper.setBlock(pos.below(), Blocks.GRASS_BLOCK);
		helper.setBlock(pos, Blocks.TORCHFLOWER);
		helper.succeedWhen(() -> helper.assertTrue(helper.getLevel().getBrightness(LightLayer.BLOCK, helper.absolutePos(pos.above())) >= 11, "the light spreads"));
	}

	@GameTest
	public void fastJoinWaitsForLess(GameTestHelper helper) {
		helper.assertValueEqual(Performance.spawnRadius(3), 1, Component.literal("chunks to wait for"));
		helper.succeed();
	}

	@GameTest
	public void craftingTableKeepsItems(GameTestHelper helper) {
		BlockPos pos = new BlockPos(3, 2, 3);
		BlockPos at = helper.absolutePos(pos);
		ServerLevel level = helper.getLevel();
		helper.setBlock(pos, Blocks.CRAFTING_TABLE);
		ServerPlayer first = helper.makeMockServerPlayerInLevel();
		first.setPos(Vec3.atCenterOf(at.above()));
		first.openMenu(level.getBlockState(at).getMenuProvider(level, at));
		CraftingMenu menu = (CraftingMenu) first.containerMenu;
		menu.getSlot(1).set(new ItemStack(Items.OAK_PLANKS, 5));
		menu.getSlot(4).set(new ItemStack(Items.OAK_PLANKS, 5));
		helper.assertTrue(menu.getSlot(0).getItem().is(Items.STICK), "the recipe still works");
		CraftingTableEntity table = (CraftingTableEntity) level.getBlockEntity(at);
		helper.assertTrue(table.result().is(Items.STICK), "the result shows on the table");

		// Người thứ hai mở cùng lúc thì thấy bàn trống, không nhân đôi đồ.
		ServerPlayer second = helper.makeMockServerPlayerInLevel();
		second.setPos(Vec3.atCenterOf(at.above()));
		second.openMenu(level.getBlockState(at).getMenuProvider(level, at));
		helper.assertTrue(second.containerMenu.getSlot(1).getItem().isEmpty(), "one user at a time");
		second.containerMenu.getSlot(1).set(new ItemStack(Items.DIRT, 3));
		second.closeContainer();
		helper.assertValueEqual(second.getInventory().countItem(Items.DIRT), 3, Component.literal("the second user gets items back"));

		first.containerMenu.clicked(0, 0, ContainerInput.PICKUP, first);
		first.closeContainer();
		helper.assertValueEqual(first.getInventory().countItem(Items.OAK_PLANKS), 0, Component.literal("planks given back"));
		helper.assertValueEqual(table.items().get(0).getCount() + table.items().get(3).getCount(), 8, Component.literal("planks on the table"));

		// Lưu rồi nạp lại.
		CompoundTag saved = table.saveWithFullMetadata(level.registryAccess());
		CraftingTableEntity loaded = (CraftingTableEntity) BlockEntity.loadStatic(at, level.getBlockState(at), saved, level.registryAccess());
		helper.assertValueEqual(loaded.items().get(0).getCount(), 4, Component.literal("planks after loading"));

		// Mở lại rồi phá bàn ngay lúc đang mở: rơi đúng chừng đó.
		first.openMenu(level.getBlockState(at).getMenuProvider(level, at));
		helper.assertValueEqual(first.containerMenu.getSlot(1).getItem().getCount(), 4, Component.literal("planks when opened again"));
		level.destroyBlock(at, false);
		helper.assertTrue(first.containerMenu.getSlot(1).getItem().isEmpty(), "the open grid is emptied");
		first.closeContainer();
		helper.assertValueEqual(first.getInventory().countItem(Items.OAK_PLANKS), 0, Component.literal("no copies"));
		helper.assertValueEqual(drops(helper, Items.OAK_PLANKS), 8, Component.literal("planks dropped"));
		first.discard();
		second.discard();
		helper.succeed();
	}

	@GameTest
	public void adoptsVisualWorkbenchTables(GameTestHelper helper) {
		ServerLevel level = helper.getLevel();
		BlockPos pos = new BlockPos(3, 2, 3);
		BlockPos at = helper.absolutePos(pos);
		level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack().withLevel(level),
				"setblock " + at.getX() + " " + at.getY() + " " + at.getZ() + " visualworkbench:minecraft/crafting_table{Items:[{Slot:4b,count:7,id:\"minecraft:stick\"}]}");
		helper.assertBlockPresent(Blocks.CRAFTING_TABLE, pos);
		helper.assertValueEqual(((CraftingTableEntity) level.getBlockEntity(at)).items().get(4).getCount(), 7, Component.literal("sticks kept"));
		helper.assertTrue(BuiltInRegistries.BLOCK.getValue(Identifier.parse("visualworkbench:minecraft/smithing_table")) == Blocks.SMITHING_TABLE, "smithing tables too");
		helper.assertTrue(BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(Identifier.parse("visualworkbench:crafting_table")) == CraftingTables.TYPE, "and the stored items");
		helper.setBlock(pos, Blocks.AIR);
		helper.succeed();
	}
}
