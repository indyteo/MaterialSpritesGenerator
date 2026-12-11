package fr.theoszanto.mc.materialspritesgenerator.atlas.definition;

import fr.theoszanto.mc.materialspritesgenerator.atlas.Atlas;
import net.kyori.adventure.key.Key;

import java.util.List;

@SuppressWarnings("PatternValidation") // Key#key
public record DirectorySource(String source, String prefix) implements SpriteSource {
	@Override
	public void populate(Atlas atlas, List<Key> allTextures) {
		String dir = this.source + "/";
		allTextures.stream()
				.filter(texture -> texture.value().startsWith(dir))
				.map(texture -> Key.key(texture.namespace(), this.prefix + texture.value().substring(dir.length())))
				.forEach(atlas::add);
	}
}
