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
import java.util.Map;
import javax.annotation.Nullable;
import org.sonar.check.Rule;
import org.sonar.cobol.CobolCheck;
import org.sonar.cobol.CobolGrammar;

@Rule(key = "S1481")
public class UnusedLocalVariableCheck extends CobolCheck {

  private final Map<String, AstNode> declared = new HashMap<>();
  private final Map<String, Integer> used = new HashMap<>();
  private boolean insideProcedure = false;

  @Override
  public List<AstNodeType> subscribedTo() {
    return Arrays.asList(
      CobolGrammar.WORKING_STORAGE_SECTION,
      CobolGrammar.DATA_DECLARATION,
      CobolGrammar.PROCEDURE_DIVISION,
      CobolGrammar.COBOL_IDENTIFIER
    );
  }

  @Override
  public void visitFile(@Nullable AstNode node) {
    declared.clear();
    used.clear();
    insideProcedure = false;
  }

  @Override
  public void visitNode(AstNode node) {
    if (node.is(CobolGrammar.WORKING_STORAGE_SECTION)) {
      insideProcedure = false;

    } else if (node.is(CobolGrammar.DATA_DECLARATION)) {
      AstNode parent = node.getParent();
      if (parent != null && parent.is(CobolGrammar.WORKING_STORAGE_SECTION)) {
        AstNode id = node.getFirstChild(CobolGrammar.COBOL_IDENTIFIER);
        if (id != null) {
          declared.put(id.getTokenValue().toUpperCase(), id);
        }
      }

    } else if (node.is(CobolGrammar.PROCEDURE_DIVISION)) {
      insideProcedure = true;

    } else if (node.is(CobolGrammar.COBOL_IDENTIFIER) && insideProcedure) {
      String name = node.getTokenValue().toUpperCase();
      used.merge(name, 1, Integer::sum);
    }
  }

  @Override
  public void leaveFile(@Nullable AstNode node) {
    for (Map.Entry<String, AstNode> entry : declared.entrySet()) {
      if (!used.containsKey(entry.getKey())) {
        addIssue("Remove this unused '" + entry.getKey() + "' COBOL variable.", entry.getValue());
      }
    }
  }
}
