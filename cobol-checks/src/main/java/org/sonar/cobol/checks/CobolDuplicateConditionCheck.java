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
@Rule(key = "S1862")
public class CobolDuplicateConditionCheck extends CobolCheck {

  @Override
  public List<AstNodeType> subscribedTo() {
    return Collections.singletonList(CobolGrammar.COBOL_IF_STATEMENT);
  }

  @Override
  public void visitNode(AstNode ifNode) {
    // Only process top-level IF — nested ones are reached via the chain walk
    AstNode parent = ifNode.getParent();
    if (parent != null && parent.is(CobolGrammar.COBOL_IF_STATEMENT)) {
      return;
    }
    List<String> seenConditions = new ArrayList<>();
    AstNode current = ifNode;
    while (current != null) {
      AstNode cmp = current.getFirstChild(CobolGrammar.COBOL_COMPARISON_EXPR);
      if (cmp != null) {
        String condText = conditionText(cmp);
        if (seenConditions.contains(condText)) {
          addIssue("This condition duplicates an earlier condition in the same IF/ELSE-IF chain. Each branch should test a distinct condition.", current);
        } else {
          seenConditions.add(condText);
        }
      }
      current = elseIfChild(current);
    }
  }

  private static AstNode elseIfChild(AstNode ifNode) {
    boolean inElse = false;
    for (AstNode child : ifNode.getChildren()) {
      String val = child.getTokenValue().toUpperCase().trim();
      if ("ELSE".equals(val)) {
        inElse = true;
        continue;
      }
      if ("END-IF".equals(val)) {
        break;
      }
      if (inElse && child.is(CobolGrammar.COBOL_STATEMENT)) {
        AstNode nested = child.getFirstDescendant(CobolGrammar.COBOL_IF_STATEMENT);
        if (nested != null) {
          return nested;
        }
      }
    }
    return null;
  }

  private static String conditionText(AstNode cmp) {
    StringBuilder sb = new StringBuilder();
    for (com.sonar.sslr.api.Token t : cmp.getTokens()) {
      sb.append(t.getValue().toUpperCase()).append(" ");
    }
    return sb.toString().trim();
  }
}
