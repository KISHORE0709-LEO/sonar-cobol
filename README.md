# SonarQube Plugin – Unisys COBOL85

Static code analysis for Unisys MCP COBOL85 programs on SonarQube.

This plugin parses `.c85`, `.C85`, `.c85_m`, and `.C85_m` source files and reports
code quality and security issues using a custom COBOL grammar built on SSLR.

## Features

- 21 built-in rules covering:
  - Hardcoded values and credentials
  - Dead code detection
  - Unused paragraphs and sections
  - Cognitive complexity
  - Naming conventions
  - Line length
  - Duplicate DISPLAY statements
  - Collapsible IF statements
  - All-branches-identical detection
  - File header enforcement
  - And more

## License

Copyright 2026-2027 SonarSource Sarl.

This plugin is published under the
[Sonar Source-Available License Version 1 (SSALv1)](LICENSE.txt).

See individual files for details that specify the license applicable to each file.
Files subject to the SSALv1 will be noted in their headers.

## Building

```bash
mvn clean install -pl cobol-squid,cobol-checks,sonar-cobol-plugin
```

## Running Tests

```bash
mvn test -pl cobol-squid,cobol-checks,sonar-cobol-plugin
```
