package com.knowprocess.keycloak.theme;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ThemeStructureTest {

  private static final Path THEMES_ROOT = Path.of("src", "main", "resources", "theme");

  @ParameterizedTest(name = "{0}/{1} theme structure is valid")
  @MethodSource("themeDirectories")
  void validatesThemePropertiesAndReferencedAssets(String realmTheme, String section) throws IOException {
    Path themeDir = THEMES_ROOT.resolve(realmTheme).resolve(section);
    Path propertiesPath = themeDir.resolve("theme.properties");

    assertTrue(
        Files.isRegularFile(propertiesPath),
        () -> "Missing theme.properties at " + propertiesPath);

    Properties properties = new Properties();
    try (Reader reader = Files.newBufferedReader(propertiesPath, StandardCharsets.UTF_8)) {
      properties.load(reader);
    }

    assertReferencedFilesExist(properties, themeDir, "styles", true);
    assertReferencedFilesExist(properties, themeDir, "scripts", true);
    assertReferencedFilesExist(properties, themeDir, "logo", false);
    assertReferencedFilesExist(properties, themeDir, "favicon", false);
  }

  private static Stream<Arguments> themeDirectories() {
    return Stream.of(
        Arguments.of("knowprocess", "account"),
        Arguments.of("knowprocess", "admin"),
        Arguments.of("knowprocess", "email"),
        Arguments.of("knowprocess", "login"),
        Arguments.of("srp", "account"),
        Arguments.of("srp", "admin"),
        Arguments.of("srp", "email"),
        Arguments.of("srp", "login"));
  }

  private static void assertReferencedFilesExist(
      Properties properties,
      Path themeDir,
      String propertyName,
      boolean resourcesOnly) {
    String rawValue = properties.getProperty(propertyName);
    if (rawValue == null || rawValue.isBlank()) {
      return;
    }

    for (String token : rawValue.split(",")) {
      String reference = token.trim();
      if (reference.isEmpty()) {
        continue;
      }

      List<Path> candidates = new ArrayList<>();
      if (resourcesOnly) {
        candidates.add(themeDir.resolve("resources").resolve(reference));
      } else {
        candidates.add(themeDir.resolve(reference));
        candidates.add(themeDir.resolve("resources").resolve(reference));
      }

      boolean found = candidates.stream().anyMatch(Files::isRegularFile);
      assertTrue(
          found,
          () ->
              "Property '"
                  + propertyName
                  + "' references missing file '"
                  + reference
                  + "' in "
                  + themeDir
                  + ". Checked: "
                  + candidates);
    }
  }
}