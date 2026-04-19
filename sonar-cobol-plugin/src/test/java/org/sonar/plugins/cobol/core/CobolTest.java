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
package org.sonar.plugins.cobol.core;

import org.junit.jupiter.api.Test;
import org.sonar.api.config.internal.MapSettings;

import static org.assertj.core.api.Assertions.assertThat;

public class CobolTest {

  @Test
  public void default_suffixes() {
    MapSettings settings = new MapSettings();
    Cobol cobol = new Cobol(settings.asConfig());
    assertThat(cobol.getFileSuffixes())
      .containsExactlyInAnyOrder("c85", "C85", "c85_m", "C85_m");
  }

  @Test
  public void custom_suffixes() {
    MapSettings settings = new MapSettings();
    settings.setProperty("sonar.cobol.file.suffixes", "c85,c85_m");
    Cobol cobol = new Cobol(settings.asConfig());
    assertThat(cobol.getFileSuffixes())
      .containsExactlyInAnyOrder("c85", "c85_m");
  }

  @Test
  public void empty_custom_suffixes_falls_back_to_defaults() {
    MapSettings settings = new MapSettings();
    settings.setProperty("sonar.cobol.file.suffixes", "");
    Cobol cobol = new Cobol(settings.asConfig());
    assertThat(cobol.getFileSuffixes())
      .containsExactlyInAnyOrder("c85", "C85", "c85_m", "C85_m");
  }

  @Test
  public void language_key_and_name() {
    MapSettings settings = new MapSettings();
    Cobol cobol = new Cobol(settings.asConfig());
    assertThat(cobol.getKey()).isEqualTo("cobol");
    assertThat(cobol.getName()).isEqualTo("UNISYS COBOL85");
  }
}
