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
import org.sonar.api.server.profile.BuiltInQualityProfilesDefinition;
import org.sonar.plugins.cobol.core.Cobol;

import static org.assertj.core.api.Assertions.assertThat;

public class CobolProfileTest {

  @Test
  public void sonar_way_profile_is_defined() {
    BuiltInQualityProfilesDefinition.Context context = new BuiltInQualityProfilesDefinition.Context();
    new CobolProfile().define(context);
    BuiltInQualityProfilesDefinition.BuiltInQualityProfile profile =
      context.profile(Cobol.KEY, "Sonar way");
    assertThat(profile).isNotNull();
    assertThat(profile.language()).isEqualTo(Cobol.KEY);
    assertThat(profile.name()).isEqualTo("Sonar way");
    assertThat(profile.rules()).isNotEmpty();
  }

  @Test
  public void profile_path_uses_cobol_not_flex() {
    assertThat(CobolProfile.SONAR_WAY_PROFILE_PATH)
      .contains("cobol")
      .doesNotContain("flex");
  }
}
