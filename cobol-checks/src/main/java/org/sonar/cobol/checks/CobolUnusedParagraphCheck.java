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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.Map;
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
@Rule(key = "COBOL007")
public class CobolUnusedParagraphCheck extends CobolCheck {

  // name (upper) → declaration node
  private final Map<String, AstNode> declaredParagraphs = new HashMap<>();
  // names referenced in PERFORM
  private final Set<String> performedParagraphs = new HashSet<>();
  // track insertion order to identify the first paragraph
  private String firstParagraph = null;

  @Override
  public List<AstNodeType> subscribedTo() {
    return Arrays.asList(
      CobolGrammar.PARAGRAPH,
      CobolGrammar.PERFORM_STATEMENT
    );
  }

  @Override
  public void visitFile(@Nullable AstNode node) {
    declaredParagraphs.clear();
    performedParagraphs.clear();
    firstParagraph = null;
  }

  @Override
  public void visitNode(AstNode node) {
    if (node.is(CobolGrammar.PARAGRAPH)) {
      AstNode label = node.getFirstChild(CobolGrammar.COBOL_IDENTIFIER);
      if (label != null) {
        String name = label.getTokenValue().toUpperCase();
        declaredParagraphs.put(name, label);
        if (firstParagraph == null) {
          firstParagraph = name;
        }
      }

    } else if (node.is(CobolGrammar.PERFORM_STATEMENT)) {
      // PERFORM_STATEMENT: PERFORM COBOL_IDENTIFIER [UNTIL ...]
      // The paragraph name is the first COBOL_IDENTIFIER child
      AstNode target = node.getFirstChild(CobolGrammar.COBOL_IDENTIFIER);
      if (target != null) {
        performedParagraphs.add(target.getTokenValue().toUpperCase());
      }
    }
  }

  @Override
  public void leaveFile(@Nullable AstNode node) {
    for (Map.Entry<String, AstNode> entry : declaredParagraphs.entrySet()) {
      String name = entry.getKey();
      // Exempt the first paragraph (entry point) and MAIN-PARA / MAIN
      if (name.equals(firstParagraph) || name.startsWith("MAIN")) {
        continue;
      }
      if (!performedParagraphs.contains(name)) {
        addIssue(
          "Paragraph '" + name + "' is defined but never called via PERFORM. Remove it or add a PERFORM call.",
          entry.getValue()
        );
      }
    }
  }
}
