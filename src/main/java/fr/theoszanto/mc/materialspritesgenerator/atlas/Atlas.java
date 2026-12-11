package fr.theoszanto.mc.materialspritesgenerator.atlas;

import net.kyori.adventure.key.Key;

import java.util.Collection;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.function.Predicate;

public class Atlas {
	private final SortedSet<Key> entries;

	public Atlas() {
		this.entries = new TreeSet<>();
	}

	public Atlas(Collection<Key> entries) {
		this.entries = new TreeSet<>(entries);
	}

	public boolean contains(Key key) {
		return this.entries.contains(key);
	}

	public void add(Key key) {
		this.entries.add(key);
	}

	public void filter(Predicate<Key> removeIf) {
		this.entries.removeIf(removeIf);
	}

	@Override
	public final boolean equals(Object o) {
		if (!(o instanceof Atlas atlas))
			return false;
		return this.entries.equals(atlas.entries);
	}

	@Override
	public int hashCode() {
		return this.entries.hashCode();
	}
}
