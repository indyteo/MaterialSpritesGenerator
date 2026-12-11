package fr.theoszanto.mc.materialspritesgenerator.atlas;

import fr.theoszanto.mc.materialspritesgenerator.atlas.definition.AtlasDefinition;
import fr.theoszanto.mc.materialspritesgenerator.utils.Http;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@SuppressWarnings("PatternValidation") // Key#key
public class Atlases {
	private final SortedMap<Key, Atlas> atlases;

	private static final String MANIFEST_URL = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json";

	public Atlases() {
		this.atlases = new TreeMap<>();
	}

	private Atlases(Map<Key, Atlas> atlases) {
		this.atlases = new TreeMap<>(atlases);
	}

	private void addAtlas(Key key, Atlas atlas) {
		this.atlases.put(key, atlas);
	}

	public @Nullable Atlas get(Key key) {
		return this.atlases.get(key);
	}

	public static Atlases loadFromExistingFiles(File atlasesFolder) {
		try (Stream<Path> list = Files.list(atlasesFolder.toPath())) {
			return new Atlases(list.map(Path::toFile).collect(Collectors.toMap(
					file -> Key.key(stripSuffix(file.getName(), ".txt")),
					file -> {
						try {
							return readAtlasAndCloseStream(new FileInputStream(file));
						} catch (FileNotFoundException e) {
							throw new UncheckedIOException(e);
						}
					}
			)));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/* package-private */ static Atlas readAtlasAndCloseStream(InputStream stream) {
		try (stream) {
			return new Atlas(new String(stream.readAllBytes()).lines()
					.map(String::trim)
					.map(s -> s.split("\t")[0])
					.filter(Predicate.not(String::isEmpty))
					.map(Key::key)
					.toList());
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	public static Atlases generateFromClientJAR(String mcVersion, Collection<Key> atlasKeys, File clientJarCacheDir) throws IOException {
		// To prevent unnecessary downloads, the client.jar file is kept in a cache directory
		File clientJarFile = new File(clientJarCacheDir, mcVersion + ".jar");

		// Retrieves the file only if not already in cache
		if (!clientJarFile.isFile()) {
			if (!clientJarCacheDir.isDirectory() && !clientJarCacheDir.mkdirs())
				throw new IOException("Unable to create directory: " + clientJarCacheDir.getAbsolutePath());

			// First fetches the manifest to find the version info URL
			String versionUrl = Http.fetchJson(MANIFEST_URL, Manifest.class).findVersionUrl(mcVersion);
			// Then fetches that URL to find the client.jar download URL
			String jarUrl = Http.fetchJson(versionUrl, VersionInfo.class).downloads().client().url();
			// Finally downloads the file directly where it should be cached
			Http.fetch(jarUrl, HttpResponse.BodyHandlers.ofFile(clientJarFile.toPath()));
		}

		// Reads the JAR file to find atlases to generate
		// Note: this implementation should be easy to adapt to read resource packs as well,
		// since a JAR file can be read as a ZIP file, and the folder structure inside is the same!
		try (JarFile jar = new JarFile(clientJarFile)) {
			// Most atlas definitions depend on actual textures instead of exhaustive listing of sprites
			// Textures are files those path matches: assets/<namespace>/textures/<key>.png
			List<Key> textures = jar.stream()
					.map(entry -> {
						String[] parts = entry.getName().split("/", 4);
						if (parts.length == 4 && parts[0].equals("assets") && parts[2].equals("textures") && parts[3].endsWith(".png"))
							return Key.key(parts[1], stripSuffix(parts[3], ".png"));
						return null;
					})
					.filter(Objects::nonNull)
					.toList();

			Atlases atlases = new Atlases();
			for (Key atlasKey : atlasKeys) {
				// Atlases are defined by a JSON file located at: assets/<namespace>/atlases/<key>.json
				JarEntry entry = jar.getJarEntry("assets/" + atlasKey.namespace() + "/atlases/" + atlasKey.value() + ".json");
				if (entry == null)
					throw new IOException("Atlas definition not found: " + atlasKey.asString());

				AtlasDefinition def = AtlasDefinition.parse(jar.getInputStream(entry));
				atlases.addAtlas(atlasKey, def.build(textures));
			}
			return atlases;
		}
	}

	private static String stripSuffix(String str, String suffix) {
		return str.endsWith(suffix) ? str.substring(0, str.length() - suffix.length()) : str;
	}

	// Simplified structure of responses for the "versions manifest" and "version info" requests from Mojang API
	// Only the values used by the above code are present here, not the full structure!
	// This is useful for two reasons:
	// 1. It makes code cleaner, no JsonObject#get with string paths, only Java field accesses (more object-oriented!);
	// 2. It allows GSON to optimize deserialization by skipping unused values.

	private record Manifest(List<Version> versions) {
		private record Version(String id, String url) {}

		public String findVersionUrl(String versionId) throws IOException {
			for (Version version : this.versions)
				if (version.id().equals(versionId))
					return version.url();
			throw new IOException("No version found for " + versionId);
		}
	}

	private record VersionInfo(Downloads downloads) {
		private record Downloads(Download client) {
			private record Download(String url) {}
		}
	}
}
