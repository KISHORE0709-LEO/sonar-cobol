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

public class CobolDuplicateBranchCheckTest {

  private static final String RESOURCES = "src/test/resources/checks/sample_programs/";
  private final CobolDuplicateBranchCheck check = new CobolDuplicateBranchCheck();

  // --- Noncompliant cases ---

  @Test
  public void partialDuplicateBranch_reportsS1871() {
    CobolVerifier.verify(new File(RESOURCES + "s1871_invalid_duplicate_branch.c85_m"), check);
  }

  // --- Compliant cases ---

  @Test
  public void threeDifferentBranches_noIssue() {
    CobolVerifier.verifyNoIssue(new File(RESOURCES + "s1871_valid_duplicate_branch.c85_m"), check);
  }

  @Test
  public void twoBranchDifferent_noIssue() {
    CobolVerifier.verifyNoIssue(new File(RESOURCES + "s3923_valid_non_identical_branches.c85_m"), check);
  }
}
