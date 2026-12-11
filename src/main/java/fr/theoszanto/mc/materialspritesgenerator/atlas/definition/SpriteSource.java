package fr.theoszanto.mc.materialspritesgenerator.atlas.definition;

import fr.theoszanto.mc.materialspritesgenerator.atlas.Atlas;
import net.kyori.adventure.key.Key;

import java.util.List;

public interface SpriteSource {
	void populate(Atlas atlas, List<Key> allTextures);
}
