# Dependencias antes y después del refactor

## Antes

```mermaid
flowchart TD
    Main --> WebService
    WebService -->|"new Datalake()"| Datalake["Datalake (negocio + acceso a S3)"]
    Datalake --> SDK["AWS SDK: S3Client, GetObjectRequest, Region, DefaultCredentialsProvider"]
    style Datalake fill:#f8d0d0,color:#000
    style SDK fill:#f8d0d0,color:#000
```

`Datalake` importaba el SDK de AWS en seis líneas:

```text
$ grep -rn "software.amazon" src
src/main/java/software/relic/Datalake.java:3:import software.amazon.awssdk.annotations.NotNull;
src/main/java/software/relic/Datalake.java:4:import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
src/main/java/software/relic/Datalake.java:5:import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
src/main/java/software/relic/Datalake.java:6:import software.amazon.awssdk.services.s3.S3Client;
src/main/java/software/relic/Datalake.java:7:import software.amazon.awssdk.services.s3.model.GetObjectRequest;
src/main/java/software/relic/Datalake.java:12:import static software.amazon.awssdk.regions.Region.US_EAST_1;
```

- La lógica de negocio (qué clave y qué línea buscar) y el acceso al proveedor estaban en la misma clase.
- `Datalake` creaba su propio cliente y sus credenciales, con el bucket y la región fijos en el código.
- `WebService` creaba `new Datalake()` en su constructor, así que la dependencia de AWS llegaba hasta la capa web y nada se podía probar sin AWS.

## Después

```mermaid
flowchart TD
    Main --> WebService
    Main --> StorageConfig
    Main --> StorageFactory
    WebService --> Datalake
    Datalake --> ObjectStorage["ObjectStorage (interfaz)"]
    StorageFactory --> S3Storage
    StorageFactory --> LocalFileStorage
    S3Storage -.->|implementa| ObjectStorage
    LocalFileStorage -.->|implementa| ObjectStorage
    FakeObjectStorage["FakeObjectStorage (solo tests)"] -.->|implementa| ObjectStorage
    S3Storage --> SDK["AWS SDK"]
    style S3Storage fill:#f8d0d0,color:#000
    style SDK fill:#f8d0d0,color:#000
```

Solo `S3Storage` conoce el SDK:

```text
$ grep -rc "software.amazon" src/main
src/main/java/software/relic/Datalake.java:0
src/main/java/software/relic/Main.java:0
src/main/java/software/relic/storage/LocalFileStorage.java:0
src/main/java/software/relic/storage/ObjectStorage.java:0
src/main/java/software/relic/storage/S3Storage.java:6
src/main/java/software/relic/storage/StorageConfig.java:0
src/main/java/software/relic/storage/StorageException.java:0
src/main/java/software/relic/storage/StorageFactory.java:0
src/main/java/software/relic/WebService.java:0
```

- `Datalake` recibe un `ObjectStorage` por constructor y no sabe qué proveedor hay detrás.
- `Main` compone la aplicación: lee la configuración, pide el almacenamiento a la fábrica y lo inyecta.
- El proveedor se elige con variables de entorno: `STORAGE_PROVIDER` (`s3` o `local`), `STORAGE_BUCKET`, `STORAGE_REGION` (por defecto `us-east-1`) y `STORAGE_ROOT`.
- Añadir otro proveedor supone un adaptador nuevo y un caso en `StorageFactory`; `Datalake` y `WebService` no cambian.
- El SDK de AWS sigue siendo una dependencia de compilación en `pom.xml`, porque la necesita `S3Storage`.
