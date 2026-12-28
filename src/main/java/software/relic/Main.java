package software.relic;

import software.relic.storage.ObjectStorage;
import software.relic.storage.StorageConfig;
import software.relic.storage.StorageFactory;

public class Main {

	public static void main(String[] args) {
		StorageConfig config = StorageConfig.from(System.getenv());
		ObjectStorage storage = StorageFactory.create(config);
		Datalake datalake = new Datalake(storage);
		WebService webService = new WebService(datalake, 7000);
		Runtime.getRuntime().addShutdownHook(new Thread(webService::close));
	}
}
