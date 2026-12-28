package software.relic;

import org.junit.jupiter.api.Test;
import software.relic.storage.FakeObjectStorage;

import static org.junit.jupiter.api.Assertions.*;

class DatalakeTest {
	private final FakeObjectStorage fake = new FakeObjectStorage()
			.put("20240101.tsv", "20240101a01\t10\n20240101a02\t20\n");
	private final Datalake datalake = new Datalake(fake);

	@Test
	void devuelveLaLineaQueContieneElId() {
		assertEquals("20240101a02\t20", datalake.get("20240101a02"));
	}

	@Test
	void usaLosOchoPrimerosCaracteresComoClave() {
		datalake.get("20240101a01");
		assertEquals("20240101.tsv", fake.requestedKeys.get(0));
	}

	@Test
	void devuelveNullSiNoHayLineaConEseId() {
		assertNull(datalake.get("20240101zzz"));
	}

	@Test
	void devuelveNullSiNoExisteElObjeto() {
		assertNull(datalake.get("20231231a01"));
	}

	@Test
	void rechazaIdsCortos() {
		assertThrows(IllegalArgumentException.class, () -> datalake.get("2024"));
	}

	@Test
	void closeCierraElAlmacenamiento() {
		datalake.close();
		assertTrue(fake.closed);
	}
}
