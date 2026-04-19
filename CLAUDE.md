# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

SonarQube Plugin – Unisys COBOL85. A static code analyzer for Unisys MCP COBOL85 programs that integrates with SonarQube. The plugin parses `.c85`, `.C85`, `.c85_m`, and `.C85_m` source files, computes metrics, and reports code quality issues.

## Build Commands

```bash
# Build entire project (skip tests)
mvn clean install -DskipTests

# Build with tests
mvn clean install

# Run unit tests for a specific module
mvn test -pl cobol-checks

# Run a single test class
mvn test -pl cobol-checks -Dtest=CobolHardcodedCredentialsCheckTest
```

## Module Structure

- **cobol-squid**: Core parsing library using SonarSource SSLR (SonarSource Language Recognizer)
  - `CobolGrammar.java` - Complete Unisys COBOL85 grammar definition
  - `CobolVisitor.java` - AST visitor base class for traversing parsed trees
  - `CobolCheck.java` - Base interface for implementing code checks

- **cobol-checks**: All code quality rules (~21 checks)
  - `CheckList.java` - Registry of all available checks
  - Each check extends `CobolVisitor` and implements `CobolCheck`

- **sonar-cobol-plugin**: SonarQube plugin assembly
  - `CobolPlugin.java` - Plugin entry point, registers extensions
  - `CobolSquidSensor.java` - Main sensor that orchestrates file analysis

- **sslr-cobol-toolkit**: Development tool for testing grammar

## Writing Checks

Checks are AST visitors that subscribe to specific grammar nodes:

```java
public class MyCheck extends CobolVisitor implements CobolCheck {
  @Override
  public List<AstNodeType> subscribedTo() {
    return Collections.singletonList(CobolGrammar.COBOL_IF_STATEMENT);
  }

  @Override
  public void visitNode(AstNode node) {
    // Analyze node and report issues
    addIssue("Message", node);
  }
}
```

Test files use comment annotations for expected issues:
```cobol
IF X > 0 END-IF. *> Noncompliant {{Expected message}}
```

## Key Dependencies

- **SSLR** (`org.sonarsource.sslr`) - Parser framework
- **sonar-plugin-api** - SonarQube plugin API (provided scope)
- **sonar-analyzer-commons** - Shared analyzer utilities

## Grammar Reference

The grammar in `CobolGrammar.java` defines all Unisys COBOL85 constructs. Key entry points:
- `COBOL_PROGRAM` - Root rule
- `IDENTIFICATION_DIVISION`, `DATA_DIVISION`, `PROCEDURE_DIVISION` - Division structure
- `PARAGRAPH`, `PROCEDURE_SECTION` - Code organisation
- `COBOL_STATEMENT` - All statement types
- `COBOL_IF_STATEMENT`, `PERFORM_STATEMENT` - Control flow
