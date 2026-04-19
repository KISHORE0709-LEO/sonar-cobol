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
@Rule(key = "COBOL006")
public class CobolDeadCodeCheck extends CobolCheck {

  @Override
  public List<AstNodeType> subscribedTo() {
    return Collections.singletonList(CobolGrammar.COBOL_IF_STATEMENT);
  }

  @Override
  public void visitNode(AstNode node) {
    AstNode comparison = node.getFirstChild(CobolGrammar.COBOL_COMPARISON_EXPR);
    if (comparison == null) {
      return;
    }

    // COBOL_COMPARISON_EXPR = COBOL_SIMPLE_EXPR [op COBOL_SIMPLE_EXPR]
    // NUMBER is a child of COBOL_SIMPLE_EXPR, not a direct child of COBOL_COMPARISON_EXPR
    List<AstNode> numbers = comparison.getDescendants(CobolGrammar.NUMBER);
    if (numbers.size() < 2) {
      return; // need both sides to be literals
    }

    List<AstNode> children = comparison.getChildren();
    // Need at least: COBOL_SIMPLE_EXPR op COBOL_SIMPLE_EXPR (3 children)
    if (children.size() < 3) {
      return;
    }

    try {
      double left = Double.parseDouble(numbers.get(0).getTokenValue().trim());
      double right = Double.parseDouble(numbers.get(1).getTokenValue().trim());

      // Operator is the middle child (not a COBOL_SIMPLE_EXPR)
      String operator = "";
      for (AstNode child : children) {
        if (!child.is(CobolGrammar.COBOL_SIMPLE_EXPR)) {
          operator = child.getTokenValue().trim();
          break;
        }
      }

      boolean alwaysFalse = isAlwaysFalse(left, operator, right);
      if (alwaysFalse) {
        addIssue(
          "Remove this unreachable code — the condition '" + (int) left + " " + operator + " " + (int) right + "' is always false.",
          node
        );
      }
    } catch (NumberFormatException ignored) {
      // not pure literals — skip
    }
  }

  private static boolean isAlwaysFalse(double left, String op, double right) {
    switch (op) {
      case "=":  return left != right;
      case ">":  return left <= right;
      case "<":  return left >= right;
      case ">=": return left < right;
      case "<=": return left > right;
      case "<>": return left == right;
      default:   return false;
    }
  }
}
