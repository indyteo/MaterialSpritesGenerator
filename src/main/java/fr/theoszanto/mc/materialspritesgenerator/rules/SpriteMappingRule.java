package fr.theoszanto.mc.materialspritesgenerator.rules;

import fr.theoszanto.mc.materialspritesgenerator.MaterialSpritesGenerator;
import fr.theoszanto.mc.materialspritesgenerator.atlas.Atlas;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.object.ObjectContents;
import net.kyori.adventure.text.object.SpriteObjectContents;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

@SuppressWarnings("PatternValidation") // Key#key
public final class SpriteMappingRule implements MappingRule {
	private final MappingRule.Abstract base;
	private @Nullable Key atlas;
	private @Nullable TextColor color;

	public SpriteMappingRule(MappingRule.Abstract base) {
		this.base = base;
	}

	@Contract("_ -> this")
	public SpriteMappingRule atlas(@Nullable Key atlas) {
		this.atlas = atlas;
		return this;
	}

	@Contract("_ -> this")
	public SpriteMappingRule color(@Nullable TextColor color) {
		this.color = color;
		return this;
	}

	private Key atlasKey() {
		return Objects.requireNonNullElse(this.atlas, SpriteObjectContents.DEFAULT_ATLAS);
	}

	@Override
	public boolean matches(String name) {
		if (!this.base.test(name))
			return false;
		// Validation is only performed if the corresponding atlas is loaded!
		// Otherwise, no validation is done, and it matches regardless of
		// whether the actual atlas contains a sprite with that key or not.
		Atlas atlas = MaterialSpritesGenerator.ATLASES.get(this.atlasKey());
		return atlas == null || atlas.contains(Key.key(this.base.process(name)));
	}

	@Override
	public String componentCode(String name) {
		StringBuilder code = new StringBuilder("sprite(");

		if (this.atlas != null)
			code.append('"').append(this.atlas.asMinimalString()).append("\", ");

		code.append('"').append(this.base.process(name)).append('"');

		if (this.color != null)
			code.append(", ").append(this.color.value());

		return code.append(')').toString();
	}

	@Override
	public Component component(String name) {
		return Component.object(ObjectContents.sprite(this.atlasKey(), Key.key(this.base.process(name))))
				.color(Objects.requireNonNullElse(this.color, NamedTextColor.WHITE));
	}
}
