Keycloak KnowProcess Themes
===========================

This project packages the `knowprocess` and `srp` Keycloak themes as a JAR and provides a sidecar init-container image for distributing the JAR to a stock Keycloak container.

The current release targets **Keycloak 26.8** and is built with **Java 21**, matching the official Keycloak container runtime line.

Build
-----

Run the Maven verification lifecycle:

```sh
mvn --batch-mode --no-transfer-progress clean verify
```

The resulting JAR is written to:

```text
target/knowprocess-theme-2.0.0.jar
```

Pull requests targeting `master` run the build and verify that the JAR contains the Keycloak theme registry and both theme families:

- `knowprocess/login`
- `knowprocess/email`
- `srp/login`
- `srp/email`

Container build
---------------

Build the sidecar image locally after creating the Maven package:

```sh
docker build \
  --build-arg JAR_FILE=target/knowprocess-theme-2.0.0.jar \
  -t keycloak-knowprocess-theme:2.0.0 \
  .
```

GitHub Packages and GHCR
-------------------------

A merge or push to `master` publishes:

- Maven package `com.knowprocess.keycloak:knowprocess-theme:2.0.0` to GitHub Packages
- GHCR image `<GHCR_OWNER>/keycloak-knowprocess-theme` tagged with `2.0.0`, the short commit SHA, and `latest`

GitHub Packages require an authenticated Maven client. Configure a Maven server with ID `github` in `~/.m2/settings.xml` using a GitHub personal access token with `read:packages` permission, then consume the theme JAR by adding the GitHub Packages repository and dependency.

Pull the published sidecar image with:

```sh
docker pull ghcr.io/<GHCR_OWNER>/keycloak-knowprocess-theme:2.0.0
```

Release History
---------------

- 2.0.0 - 11 Dec 26 - Keycloak 26.8 and Java 21 target
- 1.1.0 - 27 Nov 20 - SRP theme (functional prototype)
- 1.0.0 - 13 Oct 20 - KnowProcess theme (functional prototype)



