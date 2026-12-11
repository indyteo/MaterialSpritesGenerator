package fr.theoszanto.mc.materialspritesgenerator.atlas.definition;

import fr.theoszanto.mc.materialspritesgenerator.atlas.Atlas;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

@SuppressWarnings("PatternValidation") // Key#key
record SingleSource(String resource, @Nullable String sprite) implements SpriteSource {
	@Override
	public void populate(Atlas atlas, List<Key> allTextures) {
		atlas.add(Key.key(Objects.requireNonNullElse(this.sprite, this.resource)));
	}
}
