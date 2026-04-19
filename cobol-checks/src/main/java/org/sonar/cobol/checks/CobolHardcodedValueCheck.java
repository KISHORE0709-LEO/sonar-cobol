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
@Rule(key = "COBOL001")
public class CobolHardcodedValueCheck extends CobolCheck {

  private boolean insideProcedureDivision = false;

  @Override
  public List<AstNodeType> subscribedTo() {
    return Arrays.asList(
      CobolGrammar.PROCEDURE_DIVISION,
      CobolGrammar.MOVE_STATEMENT,
      CobolGrammar.COMPUTE_STATEMENT,
      CobolGrammar.ADD_STATEMENT,
      CobolGrammar.SUBTRACT_STATEMENT
    );
  }

  @Override
  public void visitFile(@Nullable AstNode node) {
    insideProcedureDivision = false;
  }

  @Override
  public void visitNode(AstNode node) {
    if (node.is(CobolGrammar.PROCEDURE_DIVISION)) {
      insideProcedureDivision = true;
      return;
    }
    if (!insideProcedureDivision) {
      return;
    }
    // Check every NUMBER child of the statement for hardcoded values
    for (AstNode child : node.getDescendants(CobolGrammar.NUMBER)) {
      String value = child.getTokenValue().trim();
      if (!value.equals("0") && !value.equals("1")) {
        addIssue(
          "Avoid hardcoded value '" + value + "'. Use a named constant in WORKING-STORAGE instead.",
          child
        );
      }
    }
  }

  @Override
  public void leaveNode(AstNode node) {
    if (node.is(CobolGrammar.PROCEDURE_DIVISION)) {
      insideProcedureDivision = false;
    }
  }
}
