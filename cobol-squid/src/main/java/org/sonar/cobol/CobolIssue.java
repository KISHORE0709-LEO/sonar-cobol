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

import javax.annotation.CheckForNull;
import javax.annotation.Nullable;

public class CobolIssue {

  private final Integer line;
  private final String message;
  private final Double cost;

  private CobolIssue(@Nullable Integer line, String message, @Nullable Double cost) {
    this.line = line;
    this.message = message;
    this.cost = cost;
  }

  public static CobolIssue fileIssue(String message) { return new CobolIssue(null, message, null); }
  public static CobolIssue lineIssue(int line, String message) { return new CobolIssue(line, message, null); }
  public static CobolIssue lineIssue(int line, String message, double cost) { return new CobolIssue(line, message, cost); }

  @CheckForNull public Integer line() { return line; }
  public String message() { return message; }
  @CheckForNull public Double cost() { return cost; }
}
