package software.relic.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LocalFileStorageTest {
	@TempDir
	Path dir;

	@Test
	void leeUnFicheroExistente() throws Exception {
		Files.writeString(dir.resolve("k.tsv"), "hola");
		try (InputStream in = new LocalFileStorage(dir).open("k.tsv").orElseThrow()) {
			assertEquals("hola", new String(in.readAllBytes()));
		}
	}

	@Test
	void ficheroInexistenteDevuelveVacio() {
		assertTrue(new LocalFileStorage(dir).open("no.tsv").isEmpty());
	}

	@Test
	void rechazaEscapesFueraDelDirectorioRaiz() {
		assertThrows(StorageException.class, () -> new LocalFileStorage(dir).open("../secreto.tsv"));
	}
}
