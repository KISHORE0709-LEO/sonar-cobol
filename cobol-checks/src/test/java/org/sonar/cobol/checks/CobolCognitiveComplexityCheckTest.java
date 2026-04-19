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
package org.sonar.cobol.checks;

import java.io.File;
import org.junit.jupiter.api.Test;

public class CobolCognitiveComplexityCheckTest {

  private static final String RESOURCES = "src/test/resources/checks/sample_programs/";
  private final CobolCognitiveComplexityCheck check = new CobolCognitiveComplexityCheck();

  @Test
  public void invalid_c85_m() {
    CobolVerifier.verify(new File(RESOURCES + "invalid_cognitive_complexity.c85_m"), check);
  }

  @Test
  public void valid_c85_m() {
    CobolVerifier.verifyNoIssue(new File(RESOURCES + "valid_cognitive_complexity.c85_m"), check);
  }

  @Test
  public void valid_c85() {
    CobolVerifier.verifyNoIssue(new File(RESOURCES + "valid_program.c85"), check);
  }

  @Test
  public void valid_C85_m() {
    CobolVerifier.verifyNoIssue(new File(RESOURCES + "valid_program.C85_m"), check);
  }

  @Test
  public void valid_cobol() {
    CobolVerifier.verifyNoIssue(new File(RESOURCES + "valid_program_cobol.c85_m"), check);
  }
}
