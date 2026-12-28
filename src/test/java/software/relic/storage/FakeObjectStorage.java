package software.relic.storage;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Implementacion falsa en memoria: sin red, sin disco, sin credenciales. */
public class FakeObjectStorage implements ObjectStorage {
	private final Map<String, String> objects = new HashMap<>();
	public final List<String> requestedKeys = new ArrayList<>();
	public boolean closed = false;

	public FakeObjectStorage put(String key, String content) {
		objects.put(key, content);
		return this;
	}

	@Override
	public Optional<InputStream> open(String key) {
		requestedKeys.add(key);
		String content = objects.get(key);
		if (content == null) {
			return Optional.empty();
		}
		return Optional.of(new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)));
	}

	@Override
	public void close() {
		closed = true;
	}
}
