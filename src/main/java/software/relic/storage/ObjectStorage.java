package software.relic.storage;

import java.io.Closeable;
import java.io.InputStream;
import java.util.Optional;

/**
 * Contrato de almacenamiento de objetos que ve la logica de negocio.
 * No expone ningun tipo de un SDK de proveedor.
 */
public interface ObjectStorage extends Closeable {

	/**
	 * Abre el objeto identificado por {@code key}.
	 * El llamante debe cerrar el flujo devuelto.
	 *
	 * @return el flujo, o vacio si el objeto no existe
	 * @throws StorageException ante cualquier otro fallo del backend
	 */
	Optional<InputStream> open(String key);

	@Override
	void close();
}
