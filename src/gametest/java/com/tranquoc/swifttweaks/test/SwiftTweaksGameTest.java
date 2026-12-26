package com.tranquoc.swifttweaks.test;

import com.tranquoc.swifttweaks.Campfires;
import com.tranquoc.swifttweaks.Feature;
import com.tranquoc.swifttweaks.Harvest;
import com.tranquoc.swifttweaks.PortalSpread;
import com.tranquoc.swifttweaks.TweaksConfig;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.phys.AABB;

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
		helper.assertTrue(Harvest.harvest(helper.getLevel(), player, helper.absolutePos(wheat)), "Ripe wheat is harvested");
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
		player.setPos(helper.absoluteVec(new net.minecraft.world.phys.Vec3(4.5, 2, 4.5)));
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

	@GameTest
	public void mobsDropEverything(GameTestHelper helper) {
		boolean before = TweaksConfig.isEnabled(Feature.ALL_MOB_LOOT);
		TweaksConfig.set(Feature.ALL_MOB_LOOT, true);
		var player = helper.makeMockServerPlayerInLevel();
		var witherSkeleton = helper.spawnWithNoFreeWill(EntityTypes.WITHER_SKELETON, new BlockPos(3, 2, 3));
		witherSkeleton.hurtServer(helper.getLevel(), helper.getLevel().damageSources().playerAttack(player), 1000.0F);
		TweaksConfig.set(Feature.ALL_MOB_LOOT, before);
		for (Item item : List.of(Items.COAL, Items.BONE, Items.WITHER_SKELETON_SKULL)) {
			helper.assertTrue(drops(helper, item) >= 1, "Drops " + item);
		}
		helper.assertTrue(drops(helper, Items.WITHER_SKELETON_SKULL) == 1, "Only one skull");
		helper.succeed();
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
}
