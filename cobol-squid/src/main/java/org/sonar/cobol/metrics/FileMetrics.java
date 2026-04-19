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
package org.sonar.cobol.metrics;

import com.sonar.sslr.api.AstNode;
import com.sonar.sslr.api.AstNodeType;
import com.sonar.sslr.api.GenericTokenType;
import com.sonar.sslr.api.Token;
import com.sonar.sslr.api.Trivia;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.sonar.cobol.CobolGrammar;
import org.sonar.cobol.CobolVisitorContext;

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
public class FileMetrics {

  private final List<Integer> linesOfCode = new ArrayList<>();
  private final List<Integer> commentLines = new ArrayList<>();
  private int numberOfFunctions = 0;
  private int numberOfStatements = 0;
  private final Map<Integer, Integer> executableLinesMap = new LinkedHashMap<>();

  public FileMetrics(CobolVisitorContext context) {
    AstNode root = context.rootTree();
    String content = context.fileContent();

    computeLineMetrics(content, root);

    if (root != null) {
      countNodes(root);
    }
  }

  // ---------------------------------------------------------------------------
  // Line-level metrics from raw file content + token trivia
  // ---------------------------------------------------------------------------

  private void computeLineMetrics(String content, AstNode root) {
    if (content == null) {
      return;
    }
    String[] lines = content.split("\r?\n", -1);
    for (int i = 0; i < lines.length; i++) {
      String trimmed = lines[i].trim();
      if (!trimmed.isEmpty()) {
        linesOfCode.add(i + 1);
      }
    }

    // Subtract comment lines from NCLOC and collect them separately
    if (root != null) {
      collectCommentLines(root);
      linesOfCode.removeAll(commentLines);
    }
  }

  private void collectCommentLines(AstNode node) {
    for (Token token : node.getTokens()) {
      for (Trivia trivia : token.getTrivia()) {
        if (trivia.isComment()) {
          int line = trivia.getToken().getLine();
          if (!commentLines.contains(line)) {
            commentLines.add(line);
          }
        }
      }
    }
    for (AstNode child : node.getChildren()) {
      collectCommentLines(child);
    }
  }

  // ---------------------------------------------------------------------------
  // AST-level metrics
  // ---------------------------------------------------------------------------

  private void countNodes(AstNode node) {
    AstNodeType type = node.getType();

    if (type == CobolGrammar.PARAGRAPH) {
      numberOfFunctions++;
    }

    if (isStatement(type)) {
      numberOfStatements++;
      int line = node.getTokenLine();
      executableLinesMap.put(line, 1);
    }

    for (AstNode child : node.getChildren()) {
      countNodes(child);
    }
  }

  private static boolean isStatement(AstNodeType type) {
    return type == CobolGrammar.COBOL_STATEMENT
      || type == CobolGrammar.COBOL_IF_STATEMENT
      || type == CobolGrammar.MOVE_STATEMENT
      || type == CobolGrammar.DISPLAY_STATEMENT
      || type == CobolGrammar.PERFORM_STATEMENT
      || type == CobolGrammar.COMPUTE_STATEMENT
      || type == CobolGrammar.ADD_STATEMENT
      || type == CobolGrammar.SUBTRACT_STATEMENT
      || type == CobolGrammar.STOP_STATEMENT
      || type == CobolGrammar.ACCEPT_STATEMENT;
  }

  // ---------------------------------------------------------------------------
  // Public accessors
  // ---------------------------------------------------------------------------

  public List<Integer> linesOfCode() {
    return linesOfCode;
  }

  public List<Integer> commentLines() {
    return commentLines;
  }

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
  public int numberOfFunctions() {
    return numberOfFunctions;
  }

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
  public int numberOfClasses() {
    return 0;
  }

  public int numberOfStatements() {
    return numberOfStatements;
  }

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
  public String executableLines() {
    if (executableLinesMap.isEmpty()) {
      return "";
    }
    StringBuilder sb = new StringBuilder();
    for (Map.Entry<Integer, Integer> entry : executableLinesMap.entrySet()) {
      if (sb.length() > 0) {
        sb.append(';');
      }
      sb.append(entry.getKey()).append('=').append(entry.getValue());
    }
    return sb.toString();
  }
}
