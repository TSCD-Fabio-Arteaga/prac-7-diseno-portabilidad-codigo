package software.relic.storage;

/** Fallo del backend de almacenamiento, independiente del proveedor. */
public class StorageException extends RuntimeException {
	public StorageException(String message, Throwable cause) {
		super(message, cause);
	}

	public StorageException(String message) {
		super(message);
	}
}
