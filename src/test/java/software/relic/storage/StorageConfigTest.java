package software.relic.storage;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StorageConfigTest {
	@Test
	void faltaProveedorLanzaError() {
		assertThrows(IllegalArgumentException.class, () -> StorageConfig.from(Map.of()));
	}

	@Test
	void regionPorDefectoUsEast1() {
		assertEquals("us-east-1", StorageConfig.from(Map.of("STORAGE_PROVIDER", "s3")).region());
	}

	@Test
	void proveedorLocalCreaLocalFileStorage() {
		StorageConfig cfg = StorageConfig.from(Map.of("STORAGE_PROVIDER", "local", "STORAGE_ROOT", "data"));
		assertInstanceOf(LocalFileStorage.class, StorageFactory.create(cfg));
	}

	@Test
	void proveedorDesconocidoLanzaError() {
		StorageConfig cfg = StorageConfig.from(Map.of("STORAGE_PROVIDER", "azure"));
		assertThrows(IllegalArgumentException.class, () -> StorageFactory.create(cfg));
	}

	@Test
	void s3SinBucketLanzaError() {
		StorageConfig cfg = StorageConfig.from(Map.of("STORAGE_PROVIDER", "s3"));
		assertThrows(IllegalArgumentException.class, () -> StorageFactory.create(cfg));
	}
}
