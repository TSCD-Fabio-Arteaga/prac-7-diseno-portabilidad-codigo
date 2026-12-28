package software.relic.storage;

import java.util.Map;

/** Configuracion externa del almacenamiento (variables de entorno). */
public record StorageConfig(String provider, String bucket, String region, String root) {

	public static StorageConfig from(Map<String, String> env) {
		String provider = env.get("STORAGE_PROVIDER");
		if (provider == null || provider.isBlank()) {
			throw new IllegalArgumentException("Falta la variable STORAGE_PROVIDER (s3|local)");
		}
		return new StorageConfig(
				provider.toLowerCase(),
				env.get("STORAGE_BUCKET"),
				env.getOrDefault("STORAGE_REGION", "us-east-1"),
				env.get("STORAGE_ROOT"));
	}
}
