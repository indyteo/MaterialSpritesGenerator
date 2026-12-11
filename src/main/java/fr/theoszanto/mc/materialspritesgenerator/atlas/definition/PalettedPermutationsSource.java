package fr.theoszanto.mc.materialspritesgenerator.atlas.definition;

import fr.theoszanto.mc.materialspritesgenerator.atlas.Atlas;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@SuppressWarnings("PatternValidation") // Key#key
record PalettedPermutationsSource(List<String> textures, @Nullable String separator, Map<String, String> permutations) implements SpriteSource {
	@Override
	public void populate(Atlas atlas, List<Key> allTextures) {
		String separator = Objects.requireNonNullElse(this.separator, "_");
		for (String texture : this.textures)
			for (String suffix : this.permutations.keySet())
				atlas.add(Key.key(texture + separator + suffix));
	}
}
