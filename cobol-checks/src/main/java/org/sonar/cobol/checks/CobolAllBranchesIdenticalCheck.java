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
@Rule(key = "S3923")
public class CobolAllBranchesIdenticalCheck extends CobolCheck {

  private static final String MSG_ALL_IDENTICAL =
    "Remove this conditional structure — all branches have exactly the same implementation.";

  private static final String MSG_DUPLICATE_BRANCH =
    "This branch's implementation duplicates another branch in the same conditional structure.";

  @Override
  public List<AstNodeType> subscribedTo() {
    return Collections.singletonList(CobolGrammar.COBOL_IF_STATEMENT);
  }

  @Override
  public void visitNode(AstNode ifNode) {
    // Skip nested IFs that are part of an ELSE-IF chain
    if (isElseIfChainMember(ifNode)) {
      return;
    }

    List<Branch> branches = collectBranches(ifNode);
    int count = branches.size();

    if (count < 2) {
      return;
    }

    List<String> texts = new ArrayList<>(count);
    for (Branch b : branches) {
      texts.add(b.body);
    }

    boolean allIdentical = !texts.get(0).isEmpty()
      && texts.stream().allMatch(t -> t.equals(texts.get(0)));

    if (count == 2) {
      // IF + ELSE only: S3923 when identical; S1871 suppressed
      if (allIdentical) {
        addIssue(MSG_ALL_IDENTICAL, ifNode);
      }
      return;
    }

    // count > 2
    if (allIdentical) {
      addIssue(MSG_ALL_IDENTICAL, ifNode);
      return;
    }

    // Only some branches duplicate — report S1871 on each duplicate
    reportDuplicateBranches(branches);
  }

  // ---------------------------------------------------------------------------
  // Duplicate-branch reporting (S1871, branch-count > 2, not all identical)
  // ---------------------------------------------------------------------------

  private void reportDuplicateBranches(List<Branch> branches) {
    boolean[] flagged = new boolean[branches.size()];
    for (int i = 0; i < branches.size(); i++) {
      if (flagged[i] || branches.get(i).body.isEmpty()) {
        continue;
      }
      for (int j = i + 1; j < branches.size(); j++) {
        if (!flagged[j] && branches.get(i).body.equals(branches.get(j).body)) {
          addIssueAtLine(MSG_DUPLICATE_BRANCH, branches.get(j).line);
          flagged[j] = true;
        }
      }
    }
  }

  // ---------------------------------------------------------------------------
  // Branch collection — child-node based (same pattern as CobolCollapsibleIfCheck)
  // ---------------------------------------------------------------------------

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
  private static List<Branch> collectBranches(AstNode ifNode) {
    List<Branch> result = new ArrayList<>();

    // Collect THEN-branch COBOL_STATEMENT children (before first ELSE)
    List<AstNode> thenStmts = new ArrayList<>();
    List<AstNode> elseStmts = new ArrayList<>();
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
      if (child.is(CobolGrammar.COBOL_STATEMENT)) {
        if (inElse) {
          elseStmts.add(child);
        } else {
          thenStmts.add(child);
        }
      }
    }

    result.add(new Branch(stmtsText(thenStmts), ifNode.getTokenLine()));

    if (elseStmts.isEmpty()) {
      return result; // no ELSE branch
    }

    // Check if ELSE body is a single COBOL_IF_STATEMENT (ELSE-IF pattern)
    if (elseStmts.size() == 1) {
      AstNode nestedIf = elseStmts.get(0).getFirstDescendant(CobolGrammar.COBOL_IF_STATEMENT);
      if (nestedIf == null && elseStmts.get(0).is(CobolGrammar.COBOL_IF_STATEMENT)) {
        nestedIf = elseStmts.get(0);
      }
      if (nestedIf != null) {
        // ELSE-IF: recurse into the nested IF
        result.addAll(collectBranches(nestedIf));
        return result;
      }
    }

    // Plain ELSE body
    int elseLine = findElseLine(ifNode);
    result.add(new Branch(stmtsText(elseStmts), elseLine));
    return result;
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
  private static int findElseLine(AstNode ifNode) {
    for (AstNode child : ifNode.getChildren()) {
      if ("ELSE".equalsIgnoreCase(child.getTokenValue())) {
        return child.getTokenLine();
      }
    }
    return ifNode.getTokenLine();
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
  private static String stmtsText(List<AstNode> stmts) {
    StringBuilder sb = new StringBuilder();
    for (AstNode stmt : stmts) {
      for (com.sonar.sslr.api.Token t : stmt.getTokens()) {
        String val = t.getValue().trim();
        if (!val.isEmpty()) {
          sb.append(val.toUpperCase()).append(' ');
        }
      }
    }
    return sb.toString().trim();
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
  private static boolean isElseIfChainMember(AstNode ifNode) {
    AstNode parent = ifNode.getParent();
    while (parent != null) {
      if (parent.is(CobolGrammar.COBOL_IF_STATEMENT)) {
        return true;
      }
      if (parent.is(CobolGrammar.PARAGRAPH)
        || parent.is(CobolGrammar.PROCEDURE_DIVISION)
        || parent.is(CobolGrammar.PROCEDURE_SECTION)) {
        break;
      }
      parent = parent.getParent();
    }
    return false;
  }

  // ---------------------------------------------------------------------------
  // Value holder
  // ---------------------------------------------------------------------------

  private static final class Branch {
    final String body;
    final int line;

    Branch(String body, int line) {
      this.body = body;
      this.line = line;
    }
  }
}
