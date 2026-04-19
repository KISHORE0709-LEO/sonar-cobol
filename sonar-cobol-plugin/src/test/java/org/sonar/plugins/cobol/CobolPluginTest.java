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
import org.sonar.api.Plugin;
import org.sonar.api.SonarEdition;
import org.sonar.api.SonarQubeSide;
import org.sonar.api.internal.SonarRuntimeImpl;
import org.sonar.api.utils.Version;

import static org.assertj.core.api.Assertions.assertThat;

public class CobolPluginTest {

  @Test
  public void test_plugin_extensions_count() {
    Plugin.Context context = new Plugin.Context(
      SonarRuntimeImpl.forSonarQube(Version.create(9, 9), SonarQubeSide.SERVER, SonarEdition.COMMUNITY));
    new CobolPlugin().define(context);
    // Cobol, CobolSquidSensor, CobolRulesDefinition, CobolProfile, PropertyDefinition
    assertThat(context.getExtensions()).hasSize(5);
  }

  @Test
  public void test_file_suffixes_key() {
    assertThat(CobolPlugin.FILE_SUFFIXES_KEY).isEqualTo("sonar.cobol.file.suffixes");
  }
}
