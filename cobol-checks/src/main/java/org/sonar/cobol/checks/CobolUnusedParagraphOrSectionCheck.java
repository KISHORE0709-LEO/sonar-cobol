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
@Rule(key = "COBOL.UnusedParagraphOrSectionLabelCheck")
public class CobolUnusedParagraphOrSectionCheck extends CobolCheck {

  private final Map<String, AstNode> declared = new HashMap<>();
  private final Set<String> performed = new HashSet<>();
  private String firstLabel = null;

  @Override
  public List<AstNodeType> subscribedTo() {
    return Arrays.asList(
      CobolGrammar.PARAGRAPH,
      CobolGrammar.PROCEDURE_DIVISION,
      CobolGrammar.PERFORM_STATEMENT);
  }

  @Override
  public void visitFile(@Nullable AstNode node) {
    declared.clear();
    performed.clear();
    firstLabel = null;
  }

  @Override
  public void visitNode(AstNode node) {
    if (node.is(CobolGrammar.PARAGRAPH) || node.is(CobolGrammar.PROCEDURE_DIVISION)) {
      AstNode id = node.getFirstChild(CobolGrammar.COBOL_IDENTIFIER);
      if (id != null) {
        String name = id.getTokenValue().toUpperCase();
        declared.put(name, id);
        if (firstLabel == null) {
          firstLabel = name;
        }
      }
    } else if (node.is(CobolGrammar.PERFORM_STATEMENT)) {
      AstNode id = node.getFirstChild(CobolGrammar.COBOL_IDENTIFIER);
      if (id != null) {
        performed.add(id.getTokenValue().toUpperCase());
      }
    }
  }

  @Override
  public void leaveFile(@Nullable AstNode node) {
    for (Map.Entry<String, AstNode> entry : declared.entrySet()) {
      String name = entry.getKey();
      if (name.equals(firstLabel) || name.startsWith("MAIN")) {
        continue;
      }
      if (!performed.contains(name)) {
        addIssue("Remove unused paragraph or section '" + name + "' or add a PERFORM call.", entry.getValue());
      }
    }
  }
}
