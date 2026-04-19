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

import com.sonar.sslr.api.AstNode;
import com.sonar.sslr.api.AstNodeType;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import org.sonar.check.Rule;
import org.sonar.cobol.CobolCheck;
import org.sonar.cobol.CobolGrammar;

/*
 * SonarQube Plugin - Unisys COBOL85
 * Copyright (C) 2026-2027 SonarSource Sarl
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
@Rule(key = "COBOL005")
public class CobolNamingConventionCheck extends CobolCheck {

  private static final int MIN_NAME_LENGTH = 3;

  private boolean insideWorkingStorage = false;

  @Override
  public List<AstNodeType> subscribedTo() {
    return Collections.singletonList(CobolGrammar.DATA_DECLARATION);
  }

  @Override
  public void visitFile(@Nullable AstNode node) {
    insideWorkingStorage = false;
  }

  @Override
  public void visitNode(AstNode node) {
    // Only check declarations inside WORKING-STORAGE
    AstNode parent = node.getParent();
    if (parent == null || !parent.is(CobolGrammar.WORKING_STORAGE_SECTION)) {
      return;
    }

    AstNode nameNode = node.getFirstChild(CobolGrammar.COBOL_IDENTIFIER);
    if (nameNode == null) {
      return;
    }

    String name = nameNode.getTokenValue().toUpperCase();

    if (name.length() < MIN_NAME_LENGTH) {
      addIssue(
        "Use a meaningful variable name ('" + name + "' is too short — minimum " + MIN_NAME_LENGTH + " characters).",
        nameNode
      );
    }
  }
}
