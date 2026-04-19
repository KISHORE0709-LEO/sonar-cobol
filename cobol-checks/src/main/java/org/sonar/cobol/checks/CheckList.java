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

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class CheckList {

  public static final String REPOSITORY_KEY = "cobol";
  public static final String SONAR_WAY_PROFILE = "Sonar way";

  private CheckList() {
  }

  public static List<Class<?>> getCobolChecks() {
    return Collections.unmodifiableList(Arrays.asList(
      UnusedLocalVariableCheck.class,
      CobolHardcodedValueCheck.class,
      CobolHardcodedCredentialsCheck.class,
      CobolLineLengthCheck.class,
      CobolDuplicateDisplayCheck.class,
      CobolNamingConventionCheck.class,
      CobolDeadCodeCheck.class,
      CobolUnusedParagraphCheck.class,
      CobolCognitiveComplexityCheck.class,
      CobolDataDivisionCheck.class,
      CobolAllBranchesIdenticalCheck.class,
      CobolCollapsibleIfCheck.class,
      CobolDuplicateBranchCheck.class,
      CobolDuplicateConditionCheck.class,
      CobolEmptySectionCheck.class,
      CobolFileHeaderCheck.class,
      CobolSectionTooLongCheck.class,
      CobolStatementOnSeparateLineCheck.class,
      CobolStopRunUsageCheck.class,
      CobolUnusedParagraphOrSectionCheck.class,
      CobolUnusedSectionCheck.class
    ));
  }
}
