package com.tranquoc.swifttweaks;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.tranquoc.swifttweaks.mixin.StructureStateAccessor;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;

// Cách đặt công trình cho quần xã hiếm. Cách của game chọn bừa một chunk trong mỗi ô lớn rồi mới xét quần xã, nên đầm lầy nhỏ
// hầu như không bao giờ trúng, mà để ô nhỏ lại thì đầm lầy lớn mọc đầy làng. Ở đây mỗi ô thử nhiều chunk, lấy chunk đầu tiên hợp:
// ô nào có quần xã đó thì được một làng, không hơn.
public final class OnePerArea extends RandomSpreadStructurePlacement {
	public static final MapCodec<RandomSpreadStructurePlacement> CODEC = RecordCodecBuilder.<OnePerArea>mapCodec(fields -> fields.group(
			Codec.intRange(2, 4096).fieldOf("spacing").forGetter(OnePerArea::spacing),
			Codec.intRange(1, 4096).fieldOf("separation").forGetter(OnePerArea::separation),
			Codec.intRange(0, Integer.MAX_VALUE).fieldOf("salt").forGetter(placement -> placement.salt),
			RegistryCodecs.holderSet(Registries.BIOME).fieldOf("biomes").forGetter(placement -> placement.biomes),
			Codec.intRange(1, 1000).optionalFieldOf("tries", 40).forGetter(placement -> placement.tries),
			StructureSet.CODEC.listOf().optionalFieldOf("avoid", List.of()).forGetter(placement -> placement.avoid),
			Codec.intRange(1, 16).optionalFieldOf("avoid_chunks", 8).forGetter(placement -> placement.avoidChunks)
	).apply(fields, OnePerArea::new)).xmap(placement -> placement, placement -> (OnePerArea) placement);

	private final int salt;
	private final HolderSet<Biome> biomes;
	private final int tries;
	private final List<Holder<StructureSet>> avoid;
	private final int avoidChunks;
	// Chunk đã chọn của từng ô, theo từng chiều không gian. Nhiều luồng sinh thế giới cùng hỏi.
	private final Map<ChunkGeneratorStructureState, Map<Long, Optional<ChunkPos>>> chosen = new ConcurrentHashMap<>();

	private OnePerArea(int spacing, int separation, int salt, HolderSet<Biome> biomes, int tries, List<Holder<StructureSet>> avoid, int avoidChunks) {
		super(Vec3i.ZERO, FrequencyReductionMethod.DEFAULT, 1.0F, salt, Optional.empty(), spacing, separation, RandomSpreadType.LINEAR);
		this.salt = salt;
		this.biomes = biomes;
		this.tries = tries;
		this.avoid = avoid;
		this.avoidChunks = avoidChunks;
	}

	@Override
	protected boolean isPlacementChunk(ChunkGeneratorStructureState state, int x, int z) {
		ChunkPos pick = pick(state, x, z).orElse(null);
		return pick != null && pick.x() == x && pick.z() == z;
	}

	// Lệnh /locate và bản đồ kho báu hỏi qua đây, chỉ đưa hạt giống thế giới.
	@Override
	public ChunkPos getPotentialStructureChunk(long seed, int x, int z) {
		for (ChunkGeneratorStructureState state : chosen.keySet()) {
			if (state.getLevelSeed() == seed) {
				Optional<ChunkPos> pick = pick(state, x, z);
				if (pick.isPresent()) {
					return pick.get();
				}
			}
		}
		return super.getPotentialStructureChunk(seed, x, z);
	}

	private Optional<ChunkPos> pick(ChunkGeneratorStructureState state, int x, int z) {
		int areaX = Math.floorDiv(x, spacing());
		int areaZ = Math.floorDiv(z, spacing());
		Map<Long, Optional<ChunkPos>> areas = chosen.computeIfAbsent(state, fresh -> new ConcurrentHashMap<>());
		Optional<ChunkPos> known = areas.get(ChunkPos.pack(areaX, areaZ));
		if (known == null) {
			known = search(state, areaX, areaZ);
			areas.put(ChunkPos.pack(areaX, areaZ), known);
		}
		return known;
	}

	private Optional<ChunkPos> search(ChunkGeneratorStructureState state, int areaX, int areaZ) {
		WorldgenRandom random = new WorldgenRandom(new LegacyRandomSource(0L));
		random.setLargeFeatureWithSalt(state.getLevelSeed(), areaX, areaZ, salt);
		var resolver = ((StructureStateAccessor) state).swifttweaks$biomeSource().createUncachedResolver(state.randomState());
		int room = spacing() - separation();
		for (int i = 0; i < tries; i++) {
			int x = areaX * spacing() + random.nextInt(room);
			int z = areaZ * spacing() + random.nextInt(room);
			boolean fits = true;
			// Tâm và bốn phía: làng nằm lọt trong quần xã, không sát mép. Tra ở độ cao 80 để khỏi dính quần xã hang.
			for (int side = 0; side < 5 && fits; side++) {
				int quartX = x * 4 + 2 + (side == 1 ? 4 : side == 2 ? -4 : 0);
				int quartZ = z * 4 + 2 + (side == 3 ? 4 : side == 4 ? -4 : 0);
				fits = biomes.contains(resolver.getNoiseBiome(quartX, 20, quartZ));
			}
			if (fits && avoid.stream().noneMatch(set -> state.hasStructureChunkInRange(set, x, z, avoidChunks))) {
				return Optional.of(new ChunkPos(x, z));
			}
		}
		return Optional.empty();
	}

	@Override
	public MapCodec<RandomSpreadStructurePlacement> codec() {
		return CODEC;
	}
}
