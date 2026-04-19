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
@Rule(key = "COBOL009")
public class CobolDataDivisionCheck extends CobolCheck {

  @Override
  public List<AstNodeType> subscribedTo() {
    return Collections.singletonList(CobolGrammar.DATA_DECLARATION);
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

    // Rule 1: FILLER is poor structuring — use a real name
    if (name.equals("FILLER")) {
      addIssue(
        "Replace 'FILLER' with a meaningful variable name for better code readability.",
        nameNode
      );
    }

    // Rule 2: Elementary item should have a PIC clause
    AstNode picClause = node.getFirstChild(CobolGrammar.PIC_CLAUSE);
    if (picClause == null && !name.equals("FILLER")) {
      addIssue(
        "Data item '" + name + "' is missing a PIC clause. Add a PIC clause to define its type and size.",
        nameNode
      );
    }
  }
}
