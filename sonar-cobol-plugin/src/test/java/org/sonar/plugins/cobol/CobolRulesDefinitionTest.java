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
package org.sonar.plugins.cobol;

import org.junit.jupiter.api.Test;
import org.sonar.api.SonarEdition;
import org.sonar.api.SonarQubeSide;
import org.sonar.api.SonarRuntime;
import org.sonar.api.internal.SonarRuntimeImpl;
import org.sonar.api.server.rule.RulesDefinition;
import org.sonar.api.utils.Version;
import org.sonar.cobol.checks.CheckList;
import org.sonar.plugins.cobol.core.Cobol;

import static org.assertj.core.api.Assertions.assertThat;

public class CobolRulesDefinitionTest {

  private static final SonarRuntime RUNTIME = SonarRuntimeImpl.forSonarQube(
    Version.create(9, 9), SonarQubeSide.SERVER, SonarEdition.COMMUNITY);

  @Test
  public void rules_are_loaded() {
    RulesDefinition.Context context = new RulesDefinition.Context();
    new CobolRulesDefinition(RUNTIME).define(context);

    RulesDefinition.Repository repository = context.repository(CheckList.REPOSITORY_KEY);
    assertThat(repository).isNotNull();
    assertThat(repository.language()).isEqualTo(Cobol.KEY);
    assertThat(repository.name()).isEqualTo("UNISYS COBOL85");
    assertThat(repository.rules()).isNotEmpty();
  }

  @Test
  public void rule_count_matches_checklist() {
    RulesDefinition.Context context = new RulesDefinition.Context();
    new CobolRulesDefinition(RUNTIME).define(context);

    RulesDefinition.Repository repository = context.repository(CheckList.REPOSITORY_KEY);
    assertThat(repository.rules()).hasSameSizeAs(CheckList.getCobolChecks());
  }

  @Test
  public void repository_key_is_cobol() {
    assertThat(CheckList.REPOSITORY_KEY).isEqualTo("cobol");
  }
}
