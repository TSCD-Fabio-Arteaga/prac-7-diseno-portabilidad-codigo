package software.relic.storage;

import org.junit.jupiter.api.Test;

import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

/** Contrato de ObjectStorage comprobado sobre la implementacion falsa. */
class FakeStorageContractTest {
	private final ObjectStorage storage = new FakeObjectStorage().put("k.tsv", "hola");

	@Test
	void objetoExistenteDevuelveSuContenido() throws Exception {
		try (InputStream in = storage.open("k.tsv").orElseThrow()) {
			assertEquals("hola", new String(in.readAllBytes()));
		}
	}

	@Test
	void objetoInexistenteDevuelveVacio() {
		assertTrue(storage.open("no.tsv").isEmpty());
	}
}
