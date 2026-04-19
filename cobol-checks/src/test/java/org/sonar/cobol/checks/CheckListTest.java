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

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class CheckListTest {

  @Test
  public void cobol_checks_count() {
    List<Class<?>> checks = CheckList.getCobolChecks();
    assertThat(checks).hasSize(21);
  }

  @Test
  public void cobol_checks_have_no_duplicates() {
    List<Class<?>> checks = CheckList.getCobolChecks();
    assertThat(checks).doesNotHaveDuplicates();
  }
}
