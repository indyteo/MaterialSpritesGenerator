package fr.theoszanto.mc.materialspritesgenerator.atlas;

import net.kyori.adventure.key.Key;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.InputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// The main goal of this test is to make sure that we generate the same atlases as the vanilla game.
// To validate this hypothesis, we first ensure that we can properly read an atlas file.
// Then, we compare our generated atlases with their vanilla counterparts, loaded from files.
class AtlasesTest {
	private static InputStream resource(String path) {
		InputStream stream = AtlasesTest.class.getClassLoader().getResourceAsStream(path);
		if (stream == null)
			fail("Resource not found: " + path);
		return stream;
	}

	@Test
	void testReadAtlasAndCloseStream() {
		Atlas expected = new Atlas(List.of(
				Key.key("item/apple"),
				Key.key("block/bamboo_door_top"),
				Key.key("entity/enchantment/enchanting_table_book"),
				Key.key("player"),
				Key.key("missingno")
		));
		Atlas atlas = assertDoesNotThrow(() -> Atlases.readAtlasAndCloseStream(resource("dummy_atlas.txt")));
		assertEquals(expected, atlas);
	}

	@Test
	void testGenerateFromClientJAR(@TempDir File tempDir) {
		String mcVersion = "26.3";
		List<Key> atlasKeys = List.of(
				Key.key("blocks"),
				Key.key("decorated_pot"),
				Key.key("gui"),
				Key.key("items"),
				Key.key("map_decorations"),
				Key.key("particles")
		);
		Atlases atlasesFromJar = assertDoesNotThrow(() -> Atlases.generateFromClientJAR(mcVersion, atlasKeys, tempDir));

		File clientJarFile = new File(tempDir, mcVersion + ".jar");
		assertTrue(clientJarFile.isFile());
		for (Key atlasKey : atlasKeys) {
			Atlas atlas = atlasesFromJar.get(atlasKey);
			assertNotNull(atlas);
			Atlas expected = Atlases.readAtlasAndCloseStream(resource("vanilla-atlases/" + mcVersion + "/" + atlasKey.value() + ".txt"));
			assertEquals(expected, atlas);
		}
	}
}
