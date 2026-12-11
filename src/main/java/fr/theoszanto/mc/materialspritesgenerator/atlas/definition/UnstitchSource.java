package fr.theoszanto.mc.materialspritesgenerator.atlas.definition;

import fr.theoszanto.mc.materialspritesgenerator.atlas.Atlas;
import net.kyori.adventure.key.Key;

import java.util.List;

@SuppressWarnings("PatternValidation") // Key#key
public record UnstitchSource(List<Region> regions) implements SpriteSource {
	public record Region(String sprite) {}

	@Override
	public void populate(Atlas atlas, List<Key> allTextures) {
		for (Region region : this.regions)
			atlas.add(Key.key(region.sprite()));
	}
}
