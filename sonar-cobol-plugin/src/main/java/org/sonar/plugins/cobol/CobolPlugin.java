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

import org.sonar.api.Plugin;
import org.sonar.api.config.PropertyDefinition;
import org.sonar.api.config.PropertyDefinition.ConfigScope;
import org.sonar.plugins.cobol.core.Cobol;

public class CobolPlugin implements Plugin {

  public static final String FILE_SUFFIXES_KEY = "sonar.cobol.file.suffixes";

  @Override
  public void define(Context context) {
    context.addExtensions(
      Cobol.class,

      CobolSquidSensor.class,

      CobolRulesDefinition.class,
      CobolProfile.class,

      PropertyDefinition.builder(FILE_SUFFIXES_KEY)
        .defaultValue(Cobol.DEFAULT_FILE_SUFFIXES)
        .name("File suffixes")
        .description("List of suffixes for UNISYS COBOL85 files to analyze. To not filter, leave the list empty.")
        .onConfigScopes(ConfigScope.MODULE, ConfigScope.PROJECT)
        .category(Cobol.KEY)
        .subCategory("General")
        .multiValues(true)
        .build());
  }
}
