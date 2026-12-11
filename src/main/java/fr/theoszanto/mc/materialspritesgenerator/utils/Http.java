package fr.theoszanto.mc.materialspritesgenerator.utils;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class Http {
	private static final HttpClient HTTP = HttpClient.newHttpClient();

	public static <T> T fetchJson(String url, Class<T> type) throws IOException {
		return fetch(url, jsonHandler(type));
	}

	public static <T> T fetch(String url, HttpResponse.BodyHandler<T> handler) throws IOException {
		try {
			HttpResponse<T> response = HTTP.send(HttpRequest.newBuilder(URI.create(url))
					.GET()
					.build(), handler);
			if (response.statusCode() != 200)
				throw new IOException("HTTP error code: " + response.statusCode());
			return response.body();
		} catch (InterruptedException e) {
			throw new IOException(e);
		}
	}

	private static <T> HttpResponse.BodyHandler<T> jsonHandler(Class<T> type) {
		return _ -> HttpResponse.BodySubscribers.mapping(
				HttpResponse.BodySubscribers.ofInputStream(),
				stream -> Json.readJson(stream, type)
		);
	}
}
