package fr.theoszanto.mc.materialspritesgenerator.utils;

import com.google.gson.Gson;

import java.io.InputStream;
import java.io.InputStreamReader;

public class Json {
	private static final Gson GSON = new Gson();

	public static <T> T readJson(InputStream stream, Class<T> type) {
		return readJson(GSON, stream, type);
	}

	public static <T> T readJson(Gson gson, InputStream stream, Class<T> type) {
		return gson.fromJson(new InputStreamReader(stream), type);
	}
}
