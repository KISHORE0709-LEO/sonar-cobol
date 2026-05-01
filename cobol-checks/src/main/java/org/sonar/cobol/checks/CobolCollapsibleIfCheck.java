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
import java.util.ArrayList;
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
@Rule(key = "S1066")
public class CobolCollapsibleIfCheck extends CobolCheck {

  @Override
  public List<AstNodeType> subscribedTo() {
    // Support other collapsible constructs in future (WHILE, PERFORM)
    List<AstNodeType> list = new ArrayList<>();
    list.add(CobolGrammar.COBOL_IF_STATEMENT);
    list.add(CobolGrammar.WHILE_STATEMENT);
    return list;
  }

  @Override
  public void visitNode(AstNode ifNode) {
    if (hasElseBranch(ifNode)) {
      return;
    }
    List<AstNode> thenStatements = thenBranchStatements(ifNode);
    if (thenStatements.size() != 1) {
      return;
    }
    AstNode nested = thenStatements.get(0).getFirstDescendant(CobolGrammar.COBOL_IF_STATEMENT);
    if (nested != null && !hasElseBranch(nested)) {
      addIssue("Merge this collapsible statement with its inner statement using AND.", ifNode);
    }
  }

  private static boolean hasElseBranch(AstNode ifNode) {
    for (AstNode child : ifNode.getChildren()) {
      if ("ELSE".equalsIgnoreCase(child.getTokenValue())) {
        return true;
      }
    }
    return false;
  }

  private static List<AstNode> thenBranchStatements(AstNode ifNode) {
    List<AstNode> result = new ArrayList<>();
    for (AstNode child : ifNode.getChildren()) {
      String val = child.getTokenValue().toUpperCase().trim();
      if ("ELSE".equals(val) || "END-IF".equals(val)) {
        break;
      }
      if (child.is(CobolGrammar.COBOL_STATEMENT)) {
        result.add(child);
      }
    }
    return result;
  }
}
