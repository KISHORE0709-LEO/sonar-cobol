/*
 * SonarQube Plugin - Unisys COBOL85
 * Copyright (C) 2026-2027 SonarSource Sàrl
 * mailto:info AT sonarsource DOT com
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the Sonar Source-Available License Version 1, as published by SonarSource SA.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the Sonar Source-Available License for more details.
 *
 * You should have received a copy of the Sonar Source-Available License
 * along with this program; if not, see https://sonarsource.com/license/ssal/
 */
package org.sonar.cobol;

import com.sonar.sslr.api.AstNode;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import org.junit.jupiter.api.Test;
import org.sonar.cobol.parser.CobolParser;

import static org.assertj.core.api.Assertions.assertThat;

/*
 * SonarQube Plugin - Unisys COBOL85
 * Copyright (C) 2026-2027 SonarSource Sarl
 * mailto:info AT sonarsource DOT com
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the Sonar Source-Available License Version 1, as published by SonarSource SA.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the Sonar Source-Available License for more details.
 *
 * You should have received a copy of the Sonar Source-Available License
 * along with this program; if not, see https://sonarsource.com/license/ssal/
 */
public class CobolSampleProgramsTest {

  private static final String RESOURCES = "src/test/resources/cobol/sample_programs/";

  @Test
  public void valid_c85_parses_successfully() {
    assertParsesWithRoot("valid_program.c85");
  }

  @Test
  public void invalid_c85_m_parses_successfully() {
    assertParsesWithRoot("invalid_program.c85_m");
  }

  @Test
  public void invalid_C85_parses_successfully() {
    assertParsesWithRoot("invalid_program.C85");
  }

  @Test
  public void valid_cobol_parses_successfully() {
    assertParsesWithRoot("valid_program_cobol.c85_m");
  }

  @Test
  public void valid_c85_context_has_content() {
    CobolVisitorContext ctx = context("valid_program.c85");
    assertThat(ctx.fileContent()).isNotBlank();
    assertThat(ctx.rootTree()).isNotNull();
    assertThat(ctx.parsingException()).isNull();
  }

  @Test
  public void invalid_c85_m_context_has_content() {
    CobolVisitorContext ctx = context("invalid_program.c85_m");
    assertThat(ctx.fileContent()).isNotBlank();
    assertThat(ctx.rootTree()).isNotNull();
    assertThat(ctx.parsingException()).isNull();
  }

  @Test
  public void invalid_C85_context_has_content() {
    CobolVisitorContext ctx = context("invalid_program.C85");
    assertThat(ctx.fileContent()).isNotBlank();
    assertThat(ctx.rootTree()).isNotNull();
    assertThat(ctx.parsingException()).isNull();
  }

  @Test
  public void valid_cobol_context_has_content() {
    CobolVisitorContext ctx = context("valid_program_cobol.c85_m");
    assertThat(ctx.fileContent()).isNotBlank();
    assertThat(ctx.rootTree()).isNotNull();
    assertThat(ctx.parsingException()).isNull();
  }

  // -------------------------------------------------------------------------
  // Helpers
  // -------------------------------------------------------------------------

  private static void assertParsesWithRoot(String filename) {
    CobolVisitorContext ctx = context(filename);
    assertThat(ctx.rootTree())
      .as("Expected non-null AST root for %s", filename)
      .isNotNull();
  }

  private static CobolVisitorContext context(String filename) {
    File file = new File(RESOURCES + filename);
    String content;
    try {
      content = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new IllegalStateException("Cannot read " + file, e);
    }
    try {
      AstNode root = CobolParser.parseFile(file, StandardCharsets.UTF_8);
      return new CobolVisitorContext(content, root);
    } catch (IOException e) {
      throw new IllegalStateException("Cannot parse " + file, e);
    }
  }
}
