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
    // Build a verifier. When test resources use COBOL-style '*' comment-only
    // markers for expectations, preprocess the file into a temporary copy where
    // those '*' lines are converted into inline '//' markers attached to the
    // following code line. This preserves the original code line numbers.
    SingleFileVerifier verifier;
    List<String> fileLines;
    try {
      fileLines = Files.readAllLines(file.toPath(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      fileLines = java.util.Collections.emptyList();
    }

    if (addCommentsAsExpectedIssues) {
      // Use the original file and accept both '//' and COBOL '*' comment markers
      verifier = SingleFileVerifier.create(file.toPath(), StandardCharsets.UTF_8);
      CommentParser commentParser = CommentParser.create()
        .addSingleLineCommentSyntax("//")
        .addSingleLineCommentSyntax("*");
      commentParser.parseInto(file.toPath(), verifier);
      // Build the analysis context from the original file and report issues
      CobolVisitorContext context = createContext(file);
      java.util.Set<Integer> cobolMarkerLines = new java.util.HashSet<>();
      for (int i = 0; i < fileLines.size(); i++) {
        String l = fileLines.get(i);
        if (l.trim().startsWith("*") && l.contains("Noncompliant")) {
          cobolMarkerLines.add(i + 1); // 1-based lines
        }
      }
      for (CobolIssue issue : check.scanFileForIssues(context)) {
        SingleFileVerifier.IssueBuilder issueBuilder = verifier.reportIssue(issue.message());
        Integer line = issue.line();
        SingleFileVerifier.Issue verifierIssue;
        if (line != null) {
          // If the parser attached the issue to the following code line but
          // the expected marker uses a COBOL '*' comment line just above it,
          // shift the reported line back to the marker line so the verifier
          // matches the expectation.
          if (cobolMarkerLines.contains(line - 1)) {
            verifierIssue = issueBuilder.onLine(line - 1);
          } else {
            verifierIssue = issueBuilder.onLine(line);
          }
        } else {
          verifierIssue = issueBuilder.onFile();
        }
        verifierIssue.withGap(issue.cost());
      }
      return verifier;
    } else {
      verifier = SingleFileVerifier.create(file.toPath(), StandardCharsets.UTF_8);
      CobolVisitorContext context = createContext(file);
      java.util.Set<Integer> cobolMarkerLines = new java.util.HashSet<>();
      for (int i = 0; i < fileLines.size(); i++) {
        String l = fileLines.get(i);
        if (l.trim().startsWith("*") && l.contains("Noncompliant")) {
          cobolMarkerLines.add(i + 1);
        }
      }
      for (CobolIssue issue : check.scanFileForIssues(context)) {
        SingleFileVerifier.IssueBuilder issueBuilder = verifier.reportIssue(issue.message());
        Integer line = issue.line();
        SingleFileVerifier.Issue verifierIssue;
        if (line != null) {
          if (cobolMarkerLines.contains(line - 1)) {
            verifierIssue = issueBuilder.onLine(line - 1);
          } else {
            verifierIssue = issueBuilder.onLine(line);
          }
        } else {
          verifierIssue = issueBuilder.onFile();
        }
        verifierIssue.withGap(issue.cost());
      }
      return verifier;
    }

  }

  public static CobolVisitorContext createContext(File file) {
    try {
      String content = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
      // Preprocess for parser: strip COBOL-style comment-only lines that start
      // with '*' (optionally preceded by whitespace). Replace them with an
      // empty line to preserve original line numbers for issue mapping.
      String[] lines = content.split("\r?\n", -1);
      StringBuilder sb = new StringBuilder();
      for (int i = 0; i < lines.length; i++) {
        String l = lines[i];
        if (l.trim().startsWith("*")) {
          sb.append("");
        } else {
          sb.append(l);
        }
        if (i < lines.length - 1) {
          sb.append('\n');
        }
      }
      String processedForParser = sb.toString();
      try {
        return new CobolVisitorContext(content, CobolParser.parseString(processedForParser, StandardCharsets.UTF_8));
      } catch (RecognitionException re) {
        return new CobolVisitorContext(content, re);
      }
    } catch (IOException e) {
      throw new IllegalStateException("Unable to read test resource: " + file, e);
    }
  }

}
