package software.relic;

import software.relic.storage.ObjectStorage;

import java.io.BufferedReader;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

/** Logica de negocio: localiza una venta por id. Solo conoce el contrato {@link ObjectStorage}. */
public class Datalake implements Closeable {
	private final ObjectStorage storage;

	public Datalake(ObjectStorage storage) {
		this.storage = storage;
	}

	/** @return la primera linea que contiene el id, o null si no hay objeto o linea */
	public String get(String id) {
		Optional<InputStream> stream = storage.open(keyIn(id));
		if (stream.isEmpty()) {
			return null;
		}
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream.get(), StandardCharsets.UTF_8))) {
			return reader.lines().filter(line -> line.contains(id)).findFirst().orElse(null);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static String keyIn(String id) {
		if (id == null || id.length() < 8) {
			throw new IllegalArgumentException("El id debe tener al menos 8 caracteres: " + id);
		}
		return id.substring(0, 8) + ".tsv";
	}

	@Override
	public void close() {
		storage.close();
	}
}
