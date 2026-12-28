package software.relic.storage;

import java.nio.file.Path;

/** Elige la implementacion segun la configuracion. Anadir un proveedor = anadir un caso. */
public final class StorageFactory {
	private StorageFactory() {
	}

	public static ObjectStorage create(StorageConfig config) {
		return switch (config.provider()) {
			case "s3" -> S3Storage.create(require(config.bucket(), "STORAGE_BUCKET"), config.region());
			case "local" -> new LocalFileStorage(Path.of(require(config.root(), "STORAGE_ROOT")));
			default -> throw new IllegalArgumentException(
					"STORAGE_PROVIDER no valido: '" + config.provider() + "' (valores: s3, local)");
		};
	}

	private static String require(String value, String name) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException("Falta la variable " + name);
		}
		return value;
	}
}
