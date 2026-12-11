package fr.theoszanto.mc.materialspritesgenerator.atlas.definition;

import fr.theoszanto.mc.materialspritesgenerator.atlas.Atlas;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Pattern;

record FilterSource(@Nullable String namespace, @Nullable String path) implements SpriteSource {
	@Override
	public void populate(Atlas atlas, List<Key> allTextures) {
		Predicate<String> namespaceMatcher = matcher(this.namespace);
		Predicate<String> pathMatcher = matcher(this.path);
		atlas.filter(key -> namespaceMatcher.test(key.namespace()) && pathMatcher.test(key.value()));
	}

	private static Predicate<String> matcher(@Nullable String regex) {
		return regex == null ? _ -> true : Pattern.compile(regex).asMatchPredicate();
	}
}
