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
@Rule(key = "S1461")
public class CobolUnusedSectionCheck extends CobolCheck {

  private final Map<String, AstNode> sections = new HashMap<>();
  private final Set<String> performed = new HashSet<>();
  private String firstSection = null;

  @Override
  public List<AstNodeType> subscribedTo() {
    return Arrays.asList(
      CobolGrammar.PROCEDURE_DIVISION,
      CobolGrammar.PERFORM_STATEMENT);
  }

  @Override
  public void visitFile(@Nullable AstNode node) {
    sections.clear();
    performed.clear();
    firstSection = null;
  }

  @Override
  public void visitNode(AstNode node) {
    if (node.is(CobolGrammar.PROCEDURE_DIVISION)) {
      AstNode id = node.getFirstChild(CobolGrammar.COBOL_IDENTIFIER);
      if (id != null) {
        String name = id.getTokenValue().toUpperCase();
        sections.put(name, id);
        if (firstSection == null) {
          firstSection = name;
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
    for (Map.Entry<String, AstNode> entry : sections.entrySet()) {
      String name = entry.getKey();
      if (name.equals(firstSection)) {
        continue;
      }
      if (!performed.contains(name)) {
        addIssue("Remove this unused section '" + name + "' or add a PERFORM call to it.", entry.getValue());
      }
    }
  }
}
