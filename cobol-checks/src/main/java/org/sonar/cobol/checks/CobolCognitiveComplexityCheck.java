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
@Rule(key = "COBOL008")
public class CobolCognitiveComplexityCheck extends CobolCheck {

  private static final int MAX_NESTING_DEPTH = 3;

  @Override
  public List<AstNodeType> subscribedTo() {
    return Collections.singletonList(CobolGrammar.PARAGRAPH);
  }

  @Override
  public void visitNode(AstNode paragraph) {
    int maxDepth = computeMaxNestingDepth(paragraph, 0);
    if (maxDepth > MAX_NESTING_DEPTH) {
      AstNode label = paragraph.getFirstChild(CobolGrammar.COBOL_IDENTIFIER);
      String name = label != null ? label.getTokenValue() : "unknown";
      addIssue(
        "Reduce cognitive complexity of paragraph '" + name + "' (nesting depth " + maxDepth
          + " exceeds maximum of " + MAX_NESTING_DEPTH + "). Nested conditional and control structures (IF, PERFORM, WHILE, etc.) increase cognitive load.",
        paragraph
      );
    }
  }

  private static int computeMaxNestingDepth(AstNode node, int currentDepth) {
    int max = currentDepth;
    for (AstNode child : node.getChildren()) {
      int childDepth = currentDepth;
      if (child.is(CobolGrammar.COBOL_IF_STATEMENT)
        || child.is(CobolGrammar.PERFORM_STATEMENT)
        || child.is(CobolGrammar.WHILE_STATEMENT)) {
        childDepth = currentDepth + 1;
      }
      int result = computeMaxNestingDepth(child, childDepth);
      if (result > max) {
        max = result;
      }
    }
    return max;
  }
}
