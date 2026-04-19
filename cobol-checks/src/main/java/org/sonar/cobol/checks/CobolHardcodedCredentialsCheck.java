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
import java.util.regex.Pattern;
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
@Rule(key = "COBOL010")
public class CobolHardcodedCredentialsCheck extends CobolCheck {

  // Variable name fragments that indicate sensitive data (case-insensitive)
  private static final Pattern SENSITIVE_NAME = Pattern.compile(
    "(?i).*(PASSWORD|PASSWD|PWD|SECRET|CREDENTIAL|CRED|USERNAME|USER-NAME|USERID|USER-ID"
      + "|API-KEY|APIKEY|TOKEN|AUTH-TOKEN|ACCESS-KEY|ACCESSKEY"
      + "|HOST|HOSTNAME|HOST-NAME|IPADDR|IP-ADDR|IP-ADDRESS|MACHINE-NAME).*"
  );

  // Weak default string values that are always suspicious regardless of variable name
  private static final Pattern WEAK_VALUE = Pattern.compile(
    "(?i)^(admin|administrator|password|password123|pass|secret|root|guest|test|default|changeme|letmein|welcome)$"
  );

  // IPv4 address pattern: four octets 0-255 separated by dots
  private static final Pattern IPV4 = Pattern.compile(
    "^((25[0-5]|2[0-4]\\d|[01]?\\d\\d?)\\.){3}(25[0-5]|2[0-4]\\d|[01]?\\d\\d?)$"
  );

  private static final String MESSAGE =
    "Avoid hardcoding sensitive information. Use environment variables or secure configuration instead."
      + " Remediation: use ACCEPT <var> FROM ENVIRONMENT '<NAME>' or an external configuration file.";

  @Override
  public List<AstNodeType> subscribedTo() {
    return Arrays.asList(
      CobolGrammar.DATA_DECLARATION,
      CobolGrammar.MOVE_STATEMENT
    );
  }

  // -------------------------------------------------------------------------
  // DATA DIVISION: 01 WS-PASSWORD PIC X(10) VALUE "secret".
  // -------------------------------------------------------------------------
  @Override
  public void visitNode(AstNode node) {
    if (node.is(CobolGrammar.DATA_DECLARATION)) {
      checkDataDeclaration(node);
    } else if (node.is(CobolGrammar.MOVE_STATEMENT)) {
      checkMoveStatement(node);
    }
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
  private void checkDataDeclaration(AstNode node) {
    AstNode nameNode = node.getFirstChild(CobolGrammar.COBOL_IDENTIFIER);
    AstNode valueNode = node.getFirstChild(CobolGrammar.STRING);
    if (valueNode == null) {
      return; // no string VALUE clause — nothing to flag
    }

    String literal = stripQuotes(valueNode.getTokenValue());
    String varName = nameNode != null ? nameNode.getTokenValue() : "";

    if (isSensitiveName(varName) || isWeakValue(literal) || isIpAddress(literal)) {
      addIssue(MESSAGE, valueNode);
    }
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
  private void checkMoveStatement(AstNode node) {
    AstNode stringNode = node.getFirstChild(CobolGrammar.STRING);
    if (stringNode == null) {
      return; // not a string literal move
    }

    String literal = stripQuotes(stringNode.getTokenValue());
    AstNode targetNode = node.getFirstChild(CobolGrammar.COBOL_IDENTIFIER);
    String targetName = targetNode != null ? targetNode.getTokenValue() : "";

    if (isSensitiveName(targetName) || isWeakValue(literal) || isIpAddress(literal)) {
      addIssue(MESSAGE, stringNode);
    }
  }

  // -------------------------------------------------------------------------
  // Helpers
  // -------------------------------------------------------------------------

  private static boolean isSensitiveName(String name) {
    return SENSITIVE_NAME.matcher(name).matches();
  }

  private static boolean isWeakValue(String value) {
    return WEAK_VALUE.matcher(value).matches();
  }

  private static boolean isIpAddress(String value) {
    return IPV4.matcher(value).matches();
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
  private static String stripQuotes(String token) {
    if (token.length() >= 2
      && ((token.startsWith("\"") && token.endsWith("\""))
        || (token.startsWith("'") && token.endsWith("'")))) {
      return token.substring(1, token.length() - 1);
    }
    return token;
  }
}
