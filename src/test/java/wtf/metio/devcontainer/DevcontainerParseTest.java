/*
 * SPDX-FileCopyrightText: The devcontainer.java Authors
 * SPDX-License-Identifier: 0BSD
 */
package wtf.metio.devcontainer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

class DevcontainerParseTest {

  private static final String JSON = "{\"name\":\"example\"}";
  private static final File FILE = new File("src/test/resources/name.json");

  @Test
  void parseFromString() {
    assertEquals("example", Devcontainer.parse(JSON).name());
  }

  @Test
  void parseFromStringWithMapper() {
    assertEquals("example", Devcontainer.parse(JSON, Devcontainer.defaultObjectMapper()).name());
  }

  @Test
  void parseFromFile() {
    assertEquals("example", Devcontainer.parse(FILE).name());
  }

  @Test
  void parseFromFileWithMapper() {
    assertEquals("example", Devcontainer.parse(FILE, Devcontainer.defaultObjectMapper()).name());
  }

  @Test
  void parseFromPath() {
    assertEquals("example", Devcontainer.parse(Paths.get("src/test/resources/name.json")).name());
  }

  @Test
  void parseFromPathWithMapper() {
    final ObjectMapper mapper = Devcontainer.defaultObjectMapper();
    assertEquals("example", Devcontainer.parse(Paths.get("src/test/resources/name.json"), mapper).name());
  }

  @Test
  void parseFromStringWithComments() {
    assertEquals("example", Devcontainer.parse("{\n  // line\n  /* block */ \"name\": \"example\"\n}").name());
  }

  @Test
  void rejectTrailingComma() {
    assertThrows(JacksonException.class, () -> Devcontainer.parse("{\"name\": \"example\",}"));
  }

  @Test
  void rejectInvalidGpuString() {
    assertThrows(JacksonException.class,
        () -> Devcontainer.parse("{\"hostRequirements\": {\"gpu\": \"required\"}}"));
  }

  @Test
  void preferBuildDockerfileOverLegacyDockerFile() {
    final Devcontainer devcontainer = Devcontainer.parse("""
        {"dockerFile": "Legacy", "context": "legacy", "build": {"dockerfile": "Modern", "context": "modern"}}
        """);
    assertEquals("Modern", devcontainer.build().dockerfile());
    assertEquals("modern", devcontainer.build().context());
  }

  @Test
  void ignoreLegacyContextWithoutDockerFile() {
    assertNull(Devcontainer.parse("{\"image\": \"example:123\", \"context\": \"..\"}").build());
  }

  @Test
  void jsonCreatorMirrorsRecordComponents() {
    final Method creator = Arrays.stream(Devcontainer.class.getDeclaredMethods())
        .filter(method -> method.isAnnotationPresent(JsonCreator.class))
        .findFirst()
        .orElse(null);
    assertNotNull(creator, "@JsonCreator factory");
    final RecordComponent[] components = Devcontainer.class.getRecordComponents();
    final Parameter[] parameters = creator.getParameters();
    assertEquals(components.length + 2, parameters.length, "parameter count");
    for (int index = 0; index < components.length; index++) {
      assertEquals(components[index].getName(), parameters[index].getAnnotation(JsonProperty.class).value(),
          "name of parameter " + index);
      assertEquals(components[index].getGenericType(), parameters[index].getParameterizedType(),
          "type of parameter " + index);
    }
    assertEquals("dockerFile", parameters[components.length].getAnnotation(JsonProperty.class).value());
    assertEquals("context", parameters[components.length + 1].getAnnotation(JsonProperty.class).value());
  }

}
