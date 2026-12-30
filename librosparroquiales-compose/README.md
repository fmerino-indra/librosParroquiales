# Compose Desktop

The Compose Desktop interface runs alongside the existing JavaFX application:

```shell
./gradlew :librosparroquiales-compose:run
```

Use `-PspringActiveProfile=postgres` to package the PostgreSQL profile instead of the default H2 profile. The Compose module reuses the existing model services and database resources; it does not replace or remove the JavaFX sources.

With the default H2 profile, the application asks for the existing master password or lets you create one on first launch before starting Spring. The PostgreSQL profile starts without this prompt.

The "Certificados" navigation item remains disabled because the JavaFX navigation points to `visor-certificado.fxml`, which is not present. Certificates can still be opened from a selected dashboard record, matching the existing `certificate-form.fxml` flow.
