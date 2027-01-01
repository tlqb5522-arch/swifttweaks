package com.tranquoc.swifttweaks;

import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CraftingTableBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

// Bàn chế tạo giữ lại đồ đang bày khi đóng, và đồ hiện ra trên mặt bàn. Vẫn là Bàn chế tạo của game: gỡ mod ra thì bàn còn nguyên.
public final class CraftingTables {
	private static final String OLD = "visualworkbench";

	public static final BlockEntityType<CraftingTableEntity> TYPE = FabricBlockEntityTypeBuilder.create(CraftingTableEntity::new, Blocks.CRAFTING_TABLE).build();

	private CraftingTables() {}

	static void register() {
		Identifier id = Identifier.fromNamespaceAndPath(SwiftTweaks.MOD_ID, "crafting_table");
		Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, TYPE);
		if (!FabricLoader.getInstance().isModLoaded(OLD)) {
			// Visual Workbench đã đổi bàn trong thế giới thành khối riêng của nó (visualworkbench:minecraft/crafting_table);
			// không nhận lại thì các bàn đó biến mất.
			BuiltInRegistries.BLOCK_ENTITY_TYPE.addAlias(Identifier.fromNamespaceAndPath(OLD, "crafting_table"), id);
			BuiltInRegistries.BLOCK.keySet().forEach(key -> adopt(key, BuiltInRegistries.BLOCK.getValue(key)));
			RegistryEntryAddedCallback.event(BuiltInRegistries.BLOCK).register((raw, key, block) -> adopt(key, block));
		}
	}

	private static void adopt(Identifier id, Block block) {
		if (block instanceof CraftingTableBlock) {
			BuiltInRegistries.BLOCK.addAlias(Identifier.fromNamespaceAndPath(OLD, id.getNamespace() + "/" + id.getPath()), id);
		}
	}

	public static MenuProvider keeping(MenuProvider original, Level level, BlockPos pos) {
		return new SimpleMenuProvider((containerId, inventory, player) -> {
			AbstractContainerMenu menu = original.createMenu(containerId, inventory, player);
			if (menu instanceof CraftingGrid grid && level.getBlockEntity(pos) instanceof CraftingTableEntity table && (Feature.CRAFTING_STAYS.on() || !table.isEmpty())) {
				grid.swifttweaks$use(table);
			}
			return menu;
		}, title(original));
	}

	private static Component title(MenuProvider provider) {
		return provider.getDisplayName();
	}
}
