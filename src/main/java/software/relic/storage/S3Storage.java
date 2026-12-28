package software.relic.storage;

import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.model.S3Exception;

import java.io.InputStream;
import java.util.Optional;

/** Adaptador de {@link ObjectStorage} sobre Amazon S3. Unico sitio que conoce el SDK de AWS. */
public class S3Storage implements ObjectStorage {
	private final S3Client client;
	private final String bucket;

	public S3Storage(S3Client client, String bucket) {
		this.client = client;
		this.bucket = bucket;
	}

	public static S3Storage create(String bucket, String region) {
		S3Client client = S3Client.builder()
				.region(Region.of(region))
				.credentialsProvider(DefaultCredentialsProvider.builder().build())
				.build();
		return new S3Storage(client, bucket);
	}

	@Override
	public Optional<InputStream> open(String key) {
		try {
			return Optional.of(client.getObject(GetObjectRequest.builder().bucket(bucket).key(key).build()));
		} catch (NoSuchKeyException e) {
			return Optional.empty();
		} catch (S3Exception e) {
			throw new StorageException("Error de S3 al leer '" + key + "': " + e.awsErrorDetails().errorMessage(), e);
		}
	}

	@Override
	public void close() {
		client.close();
	}
}
