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

import com.sonar.sslr.api.RecognitionException;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import org.sonar.cobol.CobolCheck;
import org.sonar.cobol.CobolIssue;
import org.sonar.cobol.CobolVisitorContext;
import org.sonar.cobol.parser.CobolParser;
import org.sonarsource.analyzer.commons.checks.verifier.CommentParser;
import org.sonarsource.analyzer.commons.checks.verifier.SingleFileVerifier;

import static org.assertj.core.api.Assertions.assertThat;

public class CobolVerifier {

  public static void verify(File file, CobolCheck check) {
    createVerifier(file, check, true).assertOneOrMoreIssues();
  }

  public static void verifyNoIssue(File file, CobolCheck check) {
    createVerifier(file, check, true).assertNoIssues();
  }

  public static void verifyNoIssueIgnoringExpected(File file, CobolCheck check) {
    createVerifier(file, check, false).assertNoIssues();
  }

  public static void verifySingleIssueOnFile(File file, CobolCheck check, String expectedIssueMessage) {
    List<CobolIssue> issues = check.scanFileForIssues(createContext(file));
    assertThat(issues).hasSize(1);
    assertThat(issues.get(0).line()).isNull();
    assertThat(issues.get(0).message()).isEqualTo(expectedIssueMessage);
  }

  private static SingleFileVerifier createVerifier(File file, CobolCheck check, boolean addCommentsAsExpectedIssues) {
    SingleFileVerifier verifier = SingleFileVerifier.create(file.toPath(), StandardCharsets.UTF_8);
    CobolVisitorContext context = createContext(file);
    for (CobolIssue issue : check.scanFileForIssues(context)) {
      SingleFileVerifier.IssueBuilder issueBuilder = verifier.reportIssue(issue.message());
      Integer line = issue.line();
      SingleFileVerifier.Issue verifierIssue;
      if (line != null) {
        verifierIssue = issueBuilder.onLine(line);
      } else {
        verifierIssue = issueBuilder.onFile();
      }
      verifierIssue.withGap(issue.cost());
    }
    if (addCommentsAsExpectedIssues) {
      CommentParser commentParser = CommentParser.create().addSingleLineCommentSyntax("//");
      commentParser.parseInto(file.toPath(), verifier);
    }
    return verifier;
  }

  private static CobolVisitorContext createContext(File file) {
    String fileContent;
    try {
      fileContent = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new IllegalStateException("Cannot read " + file, e);
    }
    CobolVisitorContext context;
    try {
      context = new CobolVisitorContext(fileContent, CobolParser.parseFile(file, StandardCharsets.UTF_8));
    } catch (RecognitionException e) {
      context = new CobolVisitorContext(fileContent, e);
    } catch (IOException e) {
      throw new IllegalStateException("Cannot read " + file, e);
    }
    return context;
  }
}
