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

import java.util.ArrayList;
import java.util.List;
import org.sonar.api.config.Configuration;
import org.sonar.api.resources.AbstractLanguage;
import org.sonar.plugins.cobol.CobolPlugin;

public class Cobol extends AbstractLanguage {

  public static final String NAME = "UNISYS COBOL85";
  public static final String KEY = "cobol";
  public static final String DEFAULT_FILE_SUFFIXES = "c85,C85,c85_m,C85_m";

  private final Configuration config;

  public Cobol(Configuration config) {
    super(KEY, NAME);
    this.config = config;
  }

  @Override
  public String[] getFileSuffixes() {
    String[] suffixes = filterEmptyStrings(config.getStringArray(CobolPlugin.FILE_SUFFIXES_KEY));
    if (suffixes.length == 0) {
      suffixes = DEFAULT_FILE_SUFFIXES.split(",");
    }
    return suffixes;
  }

  private static String[] filterEmptyStrings(String[] stringArray) {
    List<String> nonEmptyStrings = new ArrayList<>();
    for (String string : stringArray) {
      if (string != null && !string.trim().isEmpty()) {
        nonEmptyStrings.add(string.trim());
      }
    }
    return nonEmptyStrings.toArray(new String[0]);
  }
}
