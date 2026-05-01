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

@Rule(key = "S3923")
public class CobolAllBranchesIdenticalCheck extends CobolCheck {

  private static final String MSG_ALL_IDENTICAL =
    "Remove this conditional structure — all branches have exactly the same implementation.";

  @Override
  public List<AstNodeType> subscribedTo() {
    return Collections.singletonList(CobolGrammar.COBOL_IF_STATEMENT);
  }

  @Override
  public void visitNode(AstNode ifNode) {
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

    if (allIdentical) {
      addIssue(MSG_ALL_IDENTICAL, ifNode);
    }
  }

  // ---------------------------------------------------------------------------
  // Branch collection
  // ---------------------------------------------------------------------------

  static List<Branch> collectBranches(AstNode ifNode) {
    List<Branch> result = new ArrayList<>();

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
      return result;
    }

    if (elseStmts.size() == 1) {
      AstNode nestedIf = elseStmts.get(0).getFirstDescendant(CobolGrammar.COBOL_IF_STATEMENT);
      if (nestedIf == null && elseStmts.get(0).is(CobolGrammar.COBOL_IF_STATEMENT)) {
        nestedIf = elseStmts.get(0);
      }
      if (nestedIf != null) {
        result.addAll(collectBranches(nestedIf));
        return result;
      }
    }

    int elseLine = findElseLine(ifNode);
    result.add(new Branch(stmtsText(elseStmts), elseLine));
    return result;
  }

  private static int findElseLine(AstNode ifNode) {
    for (AstNode child : ifNode.getChildren()) {
      if ("ELSE".equalsIgnoreCase(child.getTokenValue())) {
        return child.getTokenLine();
      }
    }
    return ifNode.getTokenLine();
  }

  static String stmtsText(List<AstNode> stmts) {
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

  static boolean isElseIfChainMember(AstNode ifNode) {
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

  public static final class Branch {
    final String body;
    final int line;

    Branch(String body, int line) {
      this.body = body;
      this.line = line;
    }
  }
}
