package org.sonar.cobol.checks;

import java.io.File;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.sonar.cobol.CobolIssue;

public class DebugRunnerTest {

  @Test
  public void debugAllBranchesIdentical() throws Exception {
    File f = new File("src/test/resources/checks/sample_programs/s3923_invalid_all_branches_identical.c85_m");
    CobolAllBranchesIdenticalCheck check = new CobolAllBranchesIdenticalCheck();
    var ctx = CobolVerifier.createContext(f);
    if (ctx.rootTree() != null) {
      System.out.println("IF nodes: " + ctx.rootTree().getDescendants(org.sonar.cobol.CobolGrammar.COBOL_IF_STATEMENT).size());
    } else {
      System.out.println("Parse error: " + ctx.parsingException());
    }
    List<CobolIssue> issues = check.scanFileForIssues(ctx);
    System.out.println("Parsed file: " + f.getPath());
    System.out.println("Issues found: " + issues.size());
    for (CobolIssue i : issues) {
      System.out.println("- line=" + i.line() + " msg=" + i.message());
    }
    assertTrue(issues.size() > 0, "No issues detected by CobolAllBranchesIdenticalCheck for sample file");
  }
}
