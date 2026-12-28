package software.relic.storage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Optional;

/** Adaptador de {@link ObjectStorage} sobre un directorio del sistema de ficheros local. */
public class LocalFileStorage implements ObjectStorage {
	private final Path root;

	public LocalFileStorage(Path root) {
		this.root = root.toAbsolutePath().normalize();
	}

	@Override
	public Optional<InputStream> open(String key) {
		Path file = root.resolve(key).normalize();
		if (!file.startsWith(root)) {
			throw new StorageException("Clave fuera del directorio raiz: " + key);
		}
		try {
			return Optional.of(Files.newInputStream(file));
		} catch (NoSuchFileException e) {
			return Optional.empty();
		} catch (IOException e) {
			throw new StorageException("Error local al leer '" + key + "'", e);
		}
	}

	@Override
	public void close() {
		// Nada que liberar.
	}
}
