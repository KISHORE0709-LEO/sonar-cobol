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
import org.sonar.cobol.CobolGrammar;
import org.sonar.check.Rule;
import org.sonar.cobol.CobolCheck;

@Rule(key = "S1871")
public class CobolDuplicateBranchCheck extends CobolCheck {

  private static final String MSG_DUPLICATE_BRANCH =
    "This branch's implementation duplicates another branch in the same conditional structure.";

  @Override
  public List<AstNodeType> subscribedTo() {
    return Collections.singletonList(CobolGrammar.COBOL_IF_STATEMENT);
  }

  @Override
  public void visitNode(AstNode ifNode) {
    if (CobolAllBranchesIdenticalCheck.isElseIfChainMember(ifNode)) {
      return;
    }

    List<CobolAllBranchesIdenticalCheck.Branch> branches =
      CobolAllBranchesIdenticalCheck.collectBranches(ifNode);
    int count = branches.size();
    if (count < 3) {
      return;
    }

    List<String> texts = new ArrayList<>(count);
    for (CobolAllBranchesIdenticalCheck.Branch b : branches) {
      texts.add(b.body);
    }

    boolean allIdentical = !texts.get(0).isEmpty()
      && texts.stream().allMatch(t -> t.equals(texts.get(0)));
    if (allIdentical) {
      return;
    }

    boolean[] flagged = new boolean[count];
    for (int i = 0; i < count; i++) {
      if (flagged[i] || branches.get(i).body.isEmpty()) {
        continue;
      }
      for (int j = i + 1; j < count; j++) {
        if (!flagged[j] && branches.get(i).body.equals(branches.get(j).body)) {
          addIssueAtLine(MSG_DUPLICATE_BRANCH, branches.get(j).line);
          flagged[j] = true;
        }
      }
    }
  }
}
