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
@Rule(key = "S1300")
public class CobolSectionTooLongCheck extends CobolCheck {

  private static final int MAX_LINES = 50;

  @Override
  public List<AstNodeType> subscribedTo() {
    return Collections.singletonList(CobolGrammar.PROCEDURE_DIVISION);
  }

  @Override
  public void visitNode(AstNode section) {
    int firstLine = section.getTokenLine();
    int lastLine = section.getLastToken().getLine();
    int lineCount = lastLine - firstLine + 1;
    if (lineCount > MAX_LINES) {
      AstNode label = section.getFirstChild(CobolGrammar.COBOL_IDENTIFIER);
      String name = label != null ? label.getTokenValue() : "unknown";
      addIssue(
        "Section '" + name + "' has " + lineCount + " lines, which is greater than the " + MAX_LINES + " allowed.",
        section);
    }
  }
}
