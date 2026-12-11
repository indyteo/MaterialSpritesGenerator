package fr.theoszanto.mc.materialspritesgenerator.atlas.definition;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import fr.theoszanto.mc.materialspritesgenerator.atlas.Atlas;
import fr.theoszanto.mc.materialspritesgenerator.utils.Json;
import fr.theoszanto.mc.materialspritesgenerator.utils.RuntimeTypeAdapterFactory;
import net.kyori.adventure.key.Key;

import java.io.InputStream;
import java.util.List;

public record AtlasDefinition(List<SpriteSource> sources) {
	private static final Gson GSON = new GsonBuilder()
			.registerTypeAdapterFactory(RuntimeTypeAdapterFactory.of(SpriteSource.class)
					.registerSubtype(DirectorySource.class, "minecraft:directory")
					.registerSubtype(SingleSource.class, "minecraft:single")
					.registerSubtype(FilterSource.class, "minecraft:filter")
					.registerSubtype(UnstitchSource.class, "minecraft:unstitch")
					.registerSubtype(PalettedPermutationsSource.class, "minecraft:paletted_permutations"))
			.create();
	private static final Key MISSINGNO = Key.key("missingno");

	public Atlas build(List<Key> textures) {
		Atlas atlas = new Atlas();
		for (SpriteSource source : this.sources)
			source.populate(atlas, textures);
		atlas.add(MISSINGNO);
		return atlas;
	}

	public static AtlasDefinition parse(InputStream stream) {
		return Json.readJson(GSON, stream, AtlasDefinition.class);
	}
}
