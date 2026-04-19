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
package org.sonar.cobol;

import org.sonar.sslr.grammar.GrammarRuleKey;

public enum CobolPunctuator implements GrammarRuleKey {
  // COBOL punctuators
  DOT("."),
  COMMA(","),
  SEMICOLON(";"),
  COLON(":"),
  LPARENTHESIS("("),
  RPARENTHESIS(")"),
  PLUS("+"),
  MINUS("-"),
  STAR("*"),
  DIV("/"),
  EQUAL("="),
  NOTEQUAL("<>"),
  LT("<"),
  GT(">"),
  LE("<="),
  GE(">="),
  AMPERSAND("&"),
  PIPE("|"),
  DOUBLE_STAR("**"),
  QUOTE("\""),
  APOSTROPHE("'"),
  DOLLAR("$"),
  UNDERSCORE("_");
  
  // Flex punctuators needed by check classes
  // RCURLYBRACE("}"),
  // LCURLYBRACE("{"),
  // EQUAL2("=="),
  // NOTEQUAL1("!="),
  // DOUBLE_PLUS("++"),
  // DOUBLE_MINUS("--");

  private final String value;

  CobolPunctuator(String value) {
    this.value = value;
  }

  public String getValue() {
    return value;
  }
}
