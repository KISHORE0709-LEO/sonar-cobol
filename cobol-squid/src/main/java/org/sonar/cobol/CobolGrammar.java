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

import com.sonar.sslr.api.GenericTokenType;
import org.sonar.sslr.grammar.GrammarRuleKey;
import org.sonar.sslr.grammar.LexerlessGrammarBuilder;
import org.sonar.sslr.parser.LexerlessGrammar;

import java.util.List;

import static org.sonar.cobol.CobolKeyword.AS;
import static org.sonar.cobol.CobolKeyword.BREAK;
import static org.sonar.cobol.CobolKeyword.BY;
import static org.sonar.cobol.CobolKeyword.CASE;
import static org.sonar.cobol.CobolKeyword.CATCH;
import static org.sonar.cobol.CobolKeyword.CLASS;
import static org.sonar.cobol.CobolKeyword.CONST;
import static org.sonar.cobol.CobolKeyword.CONTINUE;
import static org.sonar.cobol.CobolKeyword.DEFAULT;
import static org.sonar.cobol.CobolKeyword.DELETE;
import static org.sonar.cobol.CobolKeyword.DIVIDE;
import static org.sonar.cobol.CobolKeyword.DIVISION;
import static org.sonar.cobol.CobolKeyword.DO;
import static org.sonar.cobol.CobolKeyword.DYNAMIC;
import static org.sonar.cobol.CobolKeyword.EACH;
import static org.sonar.cobol.CobolKeyword.ELSE;
import static org.sonar.cobol.CobolKeyword.END_IF;   // added
import static org.sonar.cobol.CobolKeyword.EXTENDS;
import static org.sonar.cobol.CobolKeyword.FALSE;
import static org.sonar.cobol.CobolKeyword.FINALLY;
import static org.sonar.cobol.CobolKeyword.FOR;
import static org.sonar.cobol.CobolKeyword.FUNCTION;
import static org.sonar.cobol.CobolKeyword.GET;
import static org.sonar.cobol.CobolKeyword.IDENTIFICATION;  // added 
import static org.sonar.cobol.CobolKeyword.IF;
import static org.sonar.cobol.CobolKeyword.IMPLEMENTS;
import static org.sonar.cobol.CobolKeyword.IMPORT;
import static org.sonar.cobol.CobolKeyword.IN;
import static org.sonar.cobol.CobolKeyword.INCLUDE;
import static org.sonar.cobol.CobolKeyword.INSTANCEOF;
import static org.sonar.cobol.CobolKeyword.INTERFACE;
import static org.sonar.cobol.CobolKeyword.INTERNAL;
import static org.sonar.cobol.CobolKeyword.IS;
import static org.sonar.cobol.CobolKeyword.MULTIPLY;
import static org.sonar.cobol.CobolKeyword.NAMESPACE;
import static org.sonar.cobol.CobolKeyword.NEW;
import static org.sonar.cobol.CobolKeyword.NULL;
import static org.sonar.cobol.CobolKeyword.PACKAGE;
import static org.sonar.cobol.CobolKeyword.PRIVATE;
import static org.sonar.cobol.CobolKeyword.PROTECTED;
import static org.sonar.cobol.CobolKeyword.PUBLIC;
import static org.sonar.cobol.CobolKeyword.REMAINDER;
import static org.sonar.cobol.CobolKeyword.RETURN;
import static org.sonar.cobol.CobolKeyword.SET;
import static org.sonar.cobol.CobolKeyword.STATIC;
import static org.sonar.cobol.CobolKeyword.SUPER;
import static org.sonar.cobol.CobolKeyword.SWITCH;
import static org.sonar.cobol.CobolKeyword.THIS;
import static org.sonar.cobol.CobolKeyword.THROW;
import static org.sonar.cobol.CobolKeyword.TRUE;
import static org.sonar.cobol.CobolKeyword.TRY;
import static org.sonar.cobol.CobolKeyword.TYPEOF;
import static org.sonar.cobol.CobolKeyword.USE;
import static org.sonar.cobol.CobolKeyword.VAR;
import static org.sonar.cobol.CobolKeyword.VOID;
import static org.sonar.cobol.CobolKeyword.WHILE;
import static org.sonar.cobol.CobolKeyword.WITH;
import static org.sonar.cobol.CobolKeyword.XML;
import static org.sonar.cobol.CobolKeyword.COMPUTE;
import static org.sonar.cobol.CobolKeyword.FROM;
import static org.sonar.cobol.CobolKeyword.PERFORM;
import static org.sonar.cobol.CobolKeyword.SUBTRACT;
import static org.sonar.cobol.CobolKeyword.THEN;
import static org.sonar.cobol.CobolKeyword.UNTIL;
import static org.sonar.cobol.CobolKeyword.END_PERFORM;
import static org.sonar.cobol.CobolKeyword.VARYING;
import static org.sonar.cobol.CobolPunctuator.AMPERSAND;
import static org.sonar.cobol.CobolPunctuator.COLON;
import static org.sonar.cobol.CobolPunctuator.COMMA;
import static org.sonar.cobol.CobolPunctuator.DIV;
import static org.sonar.cobol.CobolPunctuator.DOT;
import static org.sonar.cobol.CobolPunctuator.EQUAL;
import static org.sonar.cobol.CobolPunctuator.GE;
import static org.sonar.cobol.CobolPunctuator.GT;
import static org.sonar.cobol.CobolPunctuator.LE;
import static org.sonar.cobol.CobolPunctuator.LPARENTHESIS;
import static org.sonar.cobol.CobolPunctuator.LT;
import static org.sonar.cobol.CobolPunctuator.MINUS;
import static org.sonar.cobol.CobolPunctuator.NOTEQUAL;
import static org.sonar.cobol.CobolPunctuator.PIPE;
import static org.sonar.cobol.CobolPunctuator.PLUS;
import static org.sonar.cobol.CobolPunctuator.RPARENTHESIS;
import static org.sonar.cobol.CobolPunctuator.SEMICOLON;
import static org.sonar.cobol.CobolPunctuator.STAR;
import static org.sonar.cobol.CobolKeyword.MOVE;
import static org.sonar.cobol.CobolKeyword.ACCEPT;
import static org.sonar.cobol.CobolKeyword.ADD;
import static org.sonar.cobol.CobolKeyword.DATA;
import static org.sonar.cobol.CobolKeyword.DISPLAY;
import static org.sonar.cobol.CobolKeyword.ENVIRONMENT;
import static org.sonar.cobol.CobolKeyword.GIVING;
import static org.sonar.cobol.CobolKeyword.PIC;
import static org.sonar.cobol.CobolKeyword.PROCEDURE;
import static org.sonar.cobol.CobolKeyword.PROGRAM_ID;
import static org.sonar.cobol.CobolKeyword.RUN;
import static org.sonar.cobol.CobolKeyword.SECTION;
import static org.sonar.cobol.CobolKeyword.STOP;
import static org.sonar.cobol.CobolKeyword.TO;
import static org.sonar.cobol.CobolKeyword.WORKING_STORAGE;
import static org.sonar.cobol.CobolKeyword.VALUE;
import static org.sonar.cobol.CobolKeyword.FUNCTION_ABS;
import static org.sonar.cobol.CobolKeyword.FUNCTION_ACOS;
import static org.sonar.cobol.CobolKeyword.FUNCTION_ANNUITY;
import static org.sonar.cobol.CobolKeyword.FUNCTION_ASIN;
import static org.sonar.cobol.CobolKeyword.FUNCTION_ATAN;
import static org.sonar.cobol.CobolKeyword.FUNCTION_CHAR;
import static org.sonar.cobol.CobolKeyword.FUNCTION_CHAR_NATIONAL;
import static org.sonar.cobol.CobolKeyword.FUNCTION_CONVERT_TO_DISPLAY;
import static org.sonar.cobol.CobolKeyword.FUNCTION_CONVERT_TO_NATIONAL;
import static org.sonar.cobol.CobolKeyword.FUNCTION_COS;
import static org.sonar.cobol.CobolKeyword.FUNCTION_CURRENT_DATE;
import static org.sonar.cobol.CobolKeyword.FUNCTION_DATE_OF_INTEGER;
import static org.sonar.cobol.CobolKeyword.FUNCTION_DAY_OF_INTEGER;
import static org.sonar.cobol.CobolKeyword.FUNCTION_DIV;
import static org.sonar.cobol.CobolKeyword.FUNCTION_EXP;
import static org.sonar.cobol.CobolKeyword.FUNCTION_FACTORIAL;
import static org.sonar.cobol.CobolKeyword.FUNCTION_FIRSTONE;
import static org.sonar.cobol.CobolKeyword.FUNCTION_FORMATTED_SIZE;
import static org.sonar.cobol.CobolKeyword.FUNCTION_LINENUMBER;
import static org.sonar.cobol.CobolKeyword.FUNCTION_INTEGER;
import static org.sonar.cobol.CobolKeyword.FUNCTION_INTEGER_OF_DATE;
import static org.sonar.cobol.CobolKeyword.FUNCTION_INTEGER_OF_DAY;
import static org.sonar.cobol.CobolKeyword.FUNCTION_INTEGER_PART;
import static org.sonar.cobol.CobolKeyword.FUNCTION_INTEGER_OF_TIME;
import static org.sonar.cobol.CobolKeyword.FUNCTION_LENGTH;
import static org.sonar.cobol.CobolKeyword.FUNCTION_LENGTH_AN;
import static org.sonar.cobol.CobolKeyword.FUNCTION_LOG;
import static org.sonar.cobol.CobolKeyword.FUNCTION_LOG10;
import static org.sonar.cobol.CobolKeyword.FUNCTION_LOWER_CASE;
import static org.sonar.cobol.CobolKeyword.FUNCTION_MAX;
import static org.sonar.cobol.CobolKeyword.FUNCTION_MEAN;
import static org.sonar.cobol.CobolKeyword.FUNCTION_MEDIAN;
import static org.sonar.cobol.CobolKeyword.FUNCTION_MIDRANGE;
import static org.sonar.cobol.CobolKeyword.FUNCTION_MIN;
import static org.sonar.cobol.CobolKeyword.FUNCTION_MOD;
import static org.sonar.cobol.CobolKeyword.FUNCTION_NUMVAL;
import static org.sonar.cobol.CobolKeyword.FUNCTION_NUMVAL_C;
import static org.sonar.cobol.CobolKeyword.FUNCTION_ONES;
import static org.sonar.cobol.CobolKeyword.FUNCTION_ORD;
import static org.sonar.cobol.CobolKeyword.FUNCTION_ORD_MAX;
import static org.sonar.cobol.CobolKeyword.FUNCTION_ORD_MIN;
import static org.sonar.cobol.CobolKeyword.FUNCTION_PRESENT_VALUE;
import static org.sonar.cobol.CobolKeyword.FUNCTION_RANDOM;
import static org.sonar.cobol.CobolKeyword.FUNCTION_RANGE;
import static org.sonar.cobol.CobolKeyword.FUNCTION_REM;
import static org.sonar.cobol.CobolKeyword.FUNCTION_REVERSE;
import static org.sonar.cobol.CobolKeyword.FUNCTION_SIGN;
import static org.sonar.cobol.CobolKeyword.FUNCTION_SIN;
import static org.sonar.cobol.CobolKeyword.FUNCTION_SQRT;
import static org.sonar.cobol.CobolKeyword.FUNCTION_STANDARD_DEVIATION;
import static org.sonar.cobol.CobolKeyword.FUNCTION_SUM;
import static org.sonar.cobol.CobolKeyword.FUNCTION_TAN;
import static org.sonar.cobol.CobolKeyword.FUNCTION_TIME_OF_INTEGER;
import static org.sonar.cobol.CobolKeyword.FUNCTION_UPPER_CASE;
import static org.sonar.cobol.CobolKeyword.FUNCTION_VARIANCE;
import static org.sonar.cobol.CobolKeyword.FUNCTION_VERSION_OF;
import static org.sonar.cobol.CobolKeyword.FUNCTION_WHEN_COMPILED;



public enum CobolGrammar implements GrammarRuleKey {

  WHITESPACE,
  SPACING,
  SPACING_NO_LB,
  NEXT_NOT_LB,

  EOS,
  EOS_NO_LB,

  STRING,
  NUMBER,
  DECIMAL,
  HEXADECIMAL,
  OCTAL,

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
  // <editor-fold defaultstate="collapsed" desc="Expression">
  PRIMARY_EXPR,
  RESERVED_NAMESPACE,
  PARENTHESIZED_EXPR,
  PARENTHESIZED_LIST_EXPR,
  FUNCTION_EXPR,
  OBJECT_INITIALISER,
  FIELD_NAME,
  LITERAL_FIELD,
  ARRAY_INITIALISER,
  ELEMENT_LIST,
  LITERAL_ELEMENT,
  CONDITIONAL_EXPR,
  CONDITIONAL_EXPR_NO_IN,
  POSTFIX_EXPR,
  COMPOUND_ASSIGNMENT,
  LOGICAL_ASSIGNMENT,
  SUPER_EXPR,
  // Identifiers
  PROPERTY_IDENTIFIER,
  QUALIFIER,
  SIMPLE_QUALIFIED_IDENTIFIER,
  EXPR_QUALIFIED_IDENTIFIER,
  NON_ATTRIBUTE_QUALIFIED_IDENTIFIER,
  QUALIFIED_IDENTIFIER,
  BRACKETS,
  IDENTIFIER,
  IDENTIFIER_PART,
  // New expressions
  FULL_NEW_EXPR,
  FULL_NEW_SUB_EXPR,
  SHORT_NEW_EXPR,
  SHORT_NEW_SUB_EXPR,
  PROPERTY_OPERATOR,
  QUERY_OPERATOR,
  // Call expression
  ARGUMENTS,
  // Unary expression
  UNARY_EXPR,
  // Binary expression
  MULTIPLICATIVE_EXPR,
  ADDITIVE_EXPR,
  ADDITIVE_OPERATOR,
  SHIFT_EXPR,
  RELATIONAL_EXPR,
  RELATIONAL_EXPR_NO_IN,
  RELATIONAL_OPERATOR,
  RELATIONAL_OPERATOR_NO_IN,
  EQUALITY_EXPR,
  EQUALITY_EXPR_NO_IN,
  EQUALITY_OPERATOR,
  BITEWISE_AND_EXPR,
  BITEWISE_AND_EXPR_NO_IN,
  BITEWISE_XOR_EXPR,
  BITEWISE_XOR_EXPR_NO_IN,
  BITEWISE_OR_EXPR,
  BITEWISE_OR_EXPR_NO_IN,
  LOGICAL_AND_EXPR,
  LOGICAL_AND_EXPR_NO_IN,
  LOGICAL_AND_OPERATOR,
  LOGICAL_OR_EXPR,
  LOGICAL_OR_EXPR_NO_IN,
  LOGICAL_OR_OPERATOR,
  // Assignment expression
  ASSIGNMENT_EXPR,
  ASSIGNMENT_EXPR_NO_IN,
  ASSIGNMENT_OPERATOR,
  // List expression
  LIST_EXPRESSION,
  LIST_EXPRESSION_NO_IN,
  // Non assignment expression
  NON_ASSIGNMENT_EXPR,
  NON_ASSIGNMENT_EXPR_NO_IN,
  // Type expression
  TYPE_EXPR,
  TYPE_EXPR_NO_IN,
  TYPE_APPLICATION,
  VECTOR_LITERAL_EXPRESSION,
  // XML Initialiser
  XML_INITIALISER,
  XML_MARKUP,
  XML_ELEMENT,
  XML_TAG_CONTENT,
  XML_WHITESPACE,
  XML_TAG_NAME,
  XML_ATTRIBUTE,
  XML_ATTRIBUTES,
  XML_ATTRIBUTE_VALUE,
  XML_NAME,
  XML_ELEMENT_CONTENT,
  XML_TEXT,
  XML_COMMENT,
  XML_CDATA,
  XML_PI,
  KEYWORDS,
  REGULAR_EXPRESSION,
  // </editor-fold>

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
  // <editor-fold defaultstate="collapsed" desc="Definitions">
  // Variable
  VARIABLE_DEF,
  VARIABLE_DEF_NO_IN,
  VARIABLE_DEF_KIND,
  VARIABLE_BINDING_LIST,
  VARIABLE_BINDING_LIST_NO_IN,
  VARIABLE_BINDING,
  VARIABLE_BINDING_NO_IN,
  VARIABLE_INITIALISATION,
  VARIABLE_INITIALISATION_NO_IN,
  TYPED_IDENTIFIER,
  TYPED_IDENTIFIER_NO_IN,
  VARIABLE_INITIALISER,
  VARIABLE_INITIALISER_NO_IN,
  // Function
  FUNCTION_DEF,
  FUNCTION_NAME,
  FUNCTION_COMMON,
  FUNCTION_SIGNATURE,
  RESULT_TYPE,
  PARAMETERS,
  PARAMETER,
  REST_PARAMETERS,
  // Class
  CLASS_DEF,
  CLASS_NAME,
  INHERITENCE,
  CLASS_IDENTIFIERS,
  TYPE_EXPRESSION_LIST,
  // Interface
  INTERFACE_DEF,
  EXTENDS_LIST,
  // Package
  PACKAGE_DEF,
  PACKAGE_NAME,
  // Namespace
  NAMESPACE_DEF,
  NAMESPACE_BINDING,
  NAMESPACE_INITIALISATION,
  // Program
  PROGRAM,
  // </editor-fold>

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
  // <editor-fold defaultstate="collapsed" desc="Statements">
  STATEMENT,
  SUPER_STATEMENT,
  SWITCH_STATEMENT,
  IF_STATEMENT,
  DO_STATEMENT,
  WHILE_STATEMENT,
  FOR_STATEMENT,
  WITH_STATEMENT,
  CONTINUE_STATEMENT,
  BREAK_STATEMENT,
  RETURN_STATEMENT,
  THROW_STATEMENT,
  TRY_STATEMENT,
  EXPRESSION_STATEMENT,
  EXPRESSION,
  LABELED_STATEMENT,
  METADATA_STATEMENT,
  DEFAULT_XML_NAMESPACE_DIRECTIVE,
  SUB_STATEMENT,
  EMPTY_STATEMENT,
  VARIABLE_DECLARATION_STATEMENT,
  BLOCK,
  CASE_ELEMENT,
  CASE_LABEL,
  FOR_INITIALISER,
  FOR_IN_BINDING,
  CATCH_CLAUSE,
  CATCH_CLAUSES,
  DECIMAL_DIGITS,
  EXPONENT_PART,
  DECIMAL_INTEGER,
  // </editor-fold>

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
  COBOL_PROGRAM,
  IDENTIFICATION_DIVISION,
  PROGRAM_ID_PARAGRAPH,
  COBOL_IDENTIFIER,
  SECTION_NAME,
  PROCEDURE_SECTION,
  DECLARATIVES_SECTION,
  DECLARATIVES_BLOCK,
  PERFORM_STATEMENT,
  COBOL_SIMPLE_EXPR,
  COBOL_COMPARISON_EXPR,
  COBOL_FUNCTION_ARGS,
  ENVIRONMENT_DIVISION,
  DATA_DIVISION,
  WORKING_STORAGE_SECTION,
  PROCEDURE_DIVISION,
  DATA_DECLARATION,
  LEVEL_NUMBER,
  PIC_CLAUSE,
  PICTURE_STRING,
  PARAGRAPH,
  STATEMENT_LIST,
  COBOL_STATEMENT,
  COBOL_IF_STATEMENT,
  DISPLAY_STATEMENT,
  DISPLAY_ARGS,
  ACCEPT_STATEMENT,
  ADD_STATEMENT,
  MULTIPLY_STATEMENT,
  DIVIDE_STATEMENT,
  MOVE_STATEMENT,
  STOP_STATEMENT,
  COMPUTE_STATEMENT,
  SUBTRACT_STATEMENT,
  INTRINSIC_FUNCTION_CALL,
  INTRINSIC_FUNCTION_NAME,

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
  // <editor-fold defaultstate="collapsed" desc="Directives">
  DIRECTIVES,
  DIRECTIVE,
  CONFIG_CONDITION,
  ANNOTABLE_DIRECTIVE,
  USE_DIRECTIVE,
  IMPORT_DIRECTIVE,
  INCLUDE_DIRECTIVE,
  ATTRIBUTES,
  ATTRIBUTE,
  ATTRIBUTE_COMBINATION,
  ATTRIBUTE_EXPR;
  // </editor-fold>

  private static final String UNICODE_LETTER = "\\p{Lu}\\p{Ll}\\p{Lt}\\p{Lm}\\p{Lo}\\p{Nl}";
  private static final String UNICODE_DIGIT = "\\p{Nd}";
  private static final String UNICODE_COMBINING_MARK = "\\p{Mn}\\p{Mc}";
  private static final String UNICODE_CONNECTOR_PUNCTUATION = "\\p{Pc}";

  private static final String UNICODE_ESCAPE_SEQUENCE_REGEXP = "u[0-9a-fA-F]{4,4}";
  private static final String IDENTIFIER_START_REGEXP = "(?:[$_" + UNICODE_LETTER + "]|\\\\" + UNICODE_ESCAPE_SEQUENCE_REGEXP + ")";
  private static final String IDENTIFIER_PART_REGEXP = "(?:" +
    IDENTIFIER_START_REGEXP + "|[" + UNICODE_COMBINING_MARK + UNICODE_DIGIT + UNICODE_CONNECTOR_PUNCTUATION + "_-])";

  private static final String EXPONENT_PART_REGEXP = "([eE][-+]?[0-9]++)?";
  private static final String DECIMAL_INTEGER_REGEXP = "(0|([1-9][0-9]*+))";
  private static final String DECIMAL_DIGITS_REGEXP = "([0-9]*+)";
  private static final String DECIMAL_REGEXP =
    DECIMAL_INTEGER_REGEXP + "\\." + DECIMAL_DIGITS_REGEXP + "?" + EXPONENT_PART_REGEXP +
      "|\\." + DECIMAL_DIGITS_REGEXP + EXPONENT_PART_REGEXP +
      "|" + DECIMAL_INTEGER_REGEXP + EXPONENT_PART_REGEXP;

  private static final String SINGLE_LINE_COMMENT_REGEXP = "//[^\\n\\r]*+";

  private static final String MULTI_LINE_COMMENT_REGEXP = "/\\*[\\s\\S]*?\\*/";
  private static final String MULTI_LINE_COMMENT_NO_LB_REGEXP = "/\\*[^\\n\\r]*?\\*/";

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
  private static final String LINE_TERMINATOR_REGEXP = "\\n\\r\\p{Zl}\\p{Zp}";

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
  private static final String WHITESPACE_REGEXP = "\\t\\v\\f\\u0020\\u00A0\\uFEFF\\p{Zs}";

  public static final String STRING_REGEXP = "(?:\"([^\"\\\\]*+(\\\\[\\s\\S])?+)*+\"|\'([^\'\\\\]*+(\\\\[\\s\\S])?+)*+\')";

  private static final String NEWLINE_REGEXP = "(?:\\n|\\r\\n|\\r)";

  public static LexerlessGrammar createGrammar() {
    LexerlessGrammarBuilder b = LexerlessGrammarBuilder.create();



    b.rule(WHITESPACE).is(b.regexp("[" + LINE_TERMINATOR_REGEXP + WHITESPACE_REGEXP + "]*+"));

    b.rule(SPACING).is(
      b.skippedTrivia(WHITESPACE),
      b.zeroOrMore(
        b.commentTrivia(b.regexp("(?:" + SINGLE_LINE_COMMENT_REGEXP + "|" + MULTI_LINE_COMMENT_REGEXP + ")")),
        b.skippedTrivia(WHITESPACE))
    ).skip();

    b.rule(SPACING_NO_LB).is(b.zeroOrMore(b.firstOf(
      b.skippedTrivia(b.regexp("[\\s&&[^\n\r]]++")),
      b.commentTrivia(b.regexp("(?:" + SINGLE_LINE_COMMENT_REGEXP + "|" + MULTI_LINE_COMMENT_NO_LB_REGEXP + ")"))
    ))).skip();
    b.rule(NEXT_NOT_LB).is(b.nextNot(b.regexp("(?:" + "[\n\r]" + "|" + MULTI_LINE_COMMENT_REGEXP + ")"))).skip();

    b.rule(EOS).is(b.firstOf(
      b.sequence(SPACING, ";"),
      b.sequence(SPACING_NO_LB, b.regexp(NEWLINE_REGEXP)),
      b.sequence(SPACING_NO_LB, b.next("}")),
      b.sequence(SPACING, b.endOfInput())
    ));
    b.rule(EOS_NO_LB).is(b.firstOf(
      b.sequence(SPACING_NO_LB, ";"),
      b.sequence(SPACING_NO_LB, b.regexp(NEWLINE_REGEXP)),
      b.sequence(SPACING_NO_LB, b.next("}")),
      b.sequence(SPACING_NO_LB, b.endOfInput())
    ));

    punctuators(b);
    keywords(b);
    literals(b);
    expressions(b);
    statements(b);
    directives(b);
    definitions(b);
    xml(b);
    cobolStatements(b);

    b.setRootRule(PROGRAM);

    return b.build();
  }

  private static void literals(LexerlessGrammarBuilder b) {
    b.rule(STRING).is(SPACING, b.regexp(STRING_REGEXP));

    b.rule(HEXADECIMAL).is(SPACING, b.regexp("0[xX][0-9a-fA-F]++"));
    b.rule(OCTAL).is(SPACING, b.regexp("0[0-7]++"));
    b.rule(DECIMAL).is(SPACING, b.regexp(DECIMAL_REGEXP));
    b.rule(NUMBER).is(
        SPACING, b.regexp("[0-9]+")
    );


    // Regular expression according to ECMA 262
    b.rule(REGULAR_EXPRESSION).is(SPACING, b.regexp(
      "/"
        // Regular expression first char
        + "([^\\n\\r\\*\\\\/]|(\\\\[^\\n\\r]))"
        // Regular expression chars
        + "([^\\n\\r\\\\/]|(\\\\[^\\n\\r]))*"
        + "/"
        // Regular expression flags
        + IDENTIFIER_PART_REGEXP + "*+"));
  }

  private static void expressions(LexerlessGrammarBuilder b) {
    b.rule(IDENTIFIER).is(
      b.sequence(SPACING, b.nextNot(KEYWORDS), b.regexp(IDENTIFIER_START_REGEXP + IDENTIFIER_PART_REGEXP + "*"))
    );
    b.rule(IDENTIFIER_PART).is(b.regexp(IDENTIFIER_PART_REGEXP));

    b.rule(PROPERTY_IDENTIFIER).is(b.firstOf(
      IDENTIFIER,
      STAR));

    b.rule(QUALIFIER).is(b.firstOf(
      PROPERTY_IDENTIFIER,
      RESERVED_NAMESPACE));

    b.rule(SIMPLE_QUALIFIED_IDENTIFIER).is(b.firstOf(
      b.sequence(QUALIFIER, DOUBLE_COLON, PROPERTY_IDENTIFIER),
      b.sequence(QUALIFIER, DOUBLE_COLON, BRACKETS),
      PROPERTY_IDENTIFIER));

    b.rule(EXPR_QUALIFIED_IDENTIFIER).is(b.firstOf(
      b.sequence(PARENTHESIZED_EXPR, DOUBLE_COLON, PROPERTY_IDENTIFIER),
      b.sequence(PARENTHESIZED_EXPR, BRACKETS)));

    b.rule(NON_ATTRIBUTE_QUALIFIED_IDENTIFIER).is(b.firstOf(
      SIMPLE_QUALIFIED_IDENTIFIER,
      EXPR_QUALIFIED_IDENTIFIER));

    b.rule(QUALIFIED_IDENTIFIER).is(b.firstOf(
      b.sequence(AT_SIGN, BRACKETS),
      b.sequence(AT_SIGN, NON_ATTRIBUTE_QUALIFIED_IDENTIFIER),
      NON_ATTRIBUTE_QUALIFIED_IDENTIFIER));

    b.rule(PRIMARY_EXPR).is(b.firstOf(
      NULL,
      TRUE,
      FALSE,
      HEXADECIMAL,
      NUMBER,
      STRING,
      THIS,
      REGULAR_EXPRESSION,
      XML_INITIALISER,
      INTRINSIC_FUNCTION_CALL,
      QUALIFIED_IDENTIFIER,
      RESERVED_NAMESPACE,
      PARENTHESIZED_EXPR,
      ARRAY_INITIALISER,
      OBJECT_INITIALISER,
      FUNCTION_EXPR));

    b.rule(RESERVED_NAMESPACE).is(b.firstOf(PUBLIC, PRIVATE, PROTECTED, INTERNAL));

    b.rule(PARENTHESIZED_EXPR).is(LPARENTHESIS, ASSIGNMENT_EXPR, RPARENTHESIS);
    b.rule(PARENTHESIZED_LIST_EXPR).is(LPARENTHESIS, LIST_EXPRESSION, RPARENTHESIS);

    b.rule(FUNCTION_EXPR).is(b.firstOf(
      b.sequence(FUNCTION, FUNCTION_COMMON),
      b.sequence(FUNCTION, IDENTIFIER, FUNCTION_COMMON)));

    b.rule(OBJECT_INITIALISER).is(LCURLYBRACE, b.optional(LITERAL_FIELD, b.zeroOrMore(COMMA, LITERAL_FIELD)), RCURLYBRACE);
    b.rule(LITERAL_FIELD).is(FIELD_NAME, COLON, ASSIGNMENT_EXPR);
    b.rule(FIELD_NAME).is(b.firstOf(
      NON_ATTRIBUTE_QUALIFIED_IDENTIFIER,
      STRING,
      NUMBER));

    // Array initialiser
    b.rule(ARRAY_INITIALISER).is(LBRAKET, b.optional(ELEMENT_LIST), RBRAKET);
    b.rule(ELEMENT_LIST).is(b.optional(COMMA), LITERAL_ELEMENT, b.zeroOrMore(COMMA, LITERAL_ELEMENT), b.optional(COMMA));
    b.rule(LITERAL_ELEMENT).is(ASSIGNMENT_EXPR);

    // Assignement expressions
    b.rule(ASSIGNMENT_EXPR).is(b.firstOf(
      b.sequence(POSTFIX_EXPR, ASSIGNMENT_OPERATOR, ASSIGNMENT_EXPR),
      CONDITIONAL_EXPR));
    b.rule(ASSIGNMENT_EXPR_NO_IN).is(b.firstOf(
      b.sequence(POSTFIX_EXPR, ASSIGNMENT_OPERATOR, ASSIGNMENT_EXPR_NO_IN),
      CONDITIONAL_EXPR));
    b.rule(ASSIGNMENT_OPERATOR).is(b.firstOf(EQUAL1, COMPOUND_ASSIGNMENT, LOGICAL_ASSIGNMENT));
    b.rule(COMPOUND_ASSIGNMENT).is(b.firstOf(STAR_EQU, DIV_EQU, MOD_EQU, PLUS_EQU, MINUS_EQU, SL_EQU, SR_EQU, SR_EQU2, AND_EQU, XOR_EQU, OR_EQU));
    b.rule(LOGICAL_ASSIGNMENT).is(b.firstOf(ANDAND_EQU, XORXOR_EQU, OROR_EQU));

    // Super expression
    b.rule(SUPER_EXPR).is(b.firstOf(
      b.sequence(SUPER, ARGUMENTS),
      SUPER));

    b.rule(POSTFIX_EXPR).is(b.firstOf(
      FULL_NEW_EXPR,
      b.sequence(SUPER_EXPR, b.optional(PROPERTY_OPERATOR)),
      PRIMARY_EXPR,
      SHORT_NEW_EXPR),
      b.zeroOrMore(b.firstOf(
        PROPERTY_OPERATOR,
        ARGUMENTS,
        QUERY_OPERATOR,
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
 */ b.sequence(SPACING_NO_LB, NEXT_NOT_LB, DOUBLE_PLUS),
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
 */ b.sequence(SPACING_NO_LB, NEXT_NOT_LB, DOUBLE_MINUS)))
    );

    // New expressions
    b.rule(FULL_NEW_EXPR).is(NEW, b.firstOf(FULL_NEW_SUB_EXPR, VECTOR_LITERAL_EXPRESSION), ARGUMENTS);
    b.rule(FULL_NEW_SUB_EXPR).is(b.firstOf(
      PRIMARY_EXPR,
      b.sequence(FULL_NEW_EXPR, PROPERTY_OPERATOR),
      FULL_NEW_EXPR,
      b.sequence(SUPER_EXPR, PROPERTY_OPERATOR)));

    b.rule(SHORT_NEW_EXPR).is(NEW, b.firstOf(SHORT_NEW_SUB_EXPR, VECTOR_LITERAL_EXPRESSION));
    b.rule(SHORT_NEW_SUB_EXPR).is(b.firstOf(
      FULL_NEW_SUB_EXPR,
      SHORT_NEW_EXPR));

    // Property accessors
    b.rule(PROPERTY_OPERATOR).is(b.firstOf(
      b.sequence(DOT, QUALIFIED_IDENTIFIER),
      // not in specs:
      TYPE_APPLICATION,
      BRACKETS));
    b.rule(BRACKETS).is(LBRAKET, LIST_EXPRESSION, RBRAKET);

    // Query operators
    b.rule(QUERY_OPERATOR).is(b.firstOf(
      b.sequence(DOUBLE_DOT, QUALIFIED_IDENTIFIER),
      b.sequence(DOT, LPARENTHESIS, LIST_EXPRESSION, RPARENTHESIS)));

    // Call expresions
    b.rule(ARGUMENTS).is(LPARENTHESIS, b.optional(LIST_EXPRESSION), RPARENTHESIS);

    // Unary expression
    b.rule(UNARY_EXPR).is(b.firstOf(
      b.sequence(b.firstOf(DELETE, DOUBLE_PLUS, DOUBLE_MINUS), POSTFIX_EXPR),
      b.sequence(b.firstOf(VOID, TYPEOF, PLUS, MINUS, NOT, TILD), UNARY_EXPR),
      POSTFIX_EXPR)).skipIfOneChild();

    // Binary expressions
    b.rule(MULTIPLICATIVE_EXPR).is(UNARY_EXPR, b.zeroOrMore(b.firstOf(STAR, DIV, MOD), UNARY_EXPR)).skipIfOneChild();
    b.rule(ADDITIVE_EXPR).is(MULTIPLICATIVE_EXPR, b.zeroOrMore(ADDITIVE_OPERATOR, MULTIPLICATIVE_EXPR)).skipIfOneChild();
    b.rule(ADDITIVE_OPERATOR).is(b.firstOf(PLUS, MINUS, /*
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
 */ word(b, "add")));
    b.rule(SHIFT_EXPR).is(ADDITIVE_EXPR, b.zeroOrMore(b.firstOf(SL, SR2, SR), ADDITIVE_EXPR)).skipIfOneChild();

    b.rule(RELATIONAL_EXPR).is(SHIFT_EXPR, b.zeroOrMore(RELATIONAL_OPERATOR, SHIFT_EXPR)).skipIfOneChild();
    b.rule(RELATIONAL_EXPR_NO_IN).is(SHIFT_EXPR, b.zeroOrMore(RELATIONAL_OPERATOR_NO_IN, SHIFT_EXPR)).skipIfOneChild();
    b.rule(RELATIONAL_OPERATOR).is(b.firstOf(LE, GE, LT, GT, IN, INSTANCEOF, IS, AS, /*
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
 */ word(b, "le"), word(b, "ge"), word(b, "lt"), word(b, "gt")));
    b.rule(RELATIONAL_OPERATOR_NO_IN).is(b.firstOf(LE, GE, LT, GT, INSTANCEOF, IS, AS, /*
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
 */ word(b, "le"), word(b, "ge"), word(b, "lt"), word(b, "gt")));

    b.rule(EQUALITY_EXPR).is(RELATIONAL_EXPR, b.zeroOrMore(EQUALITY_OPERATOR, RELATIONAL_EXPR)).skipIfOneChild();
    b.rule(EQUALITY_EXPR_NO_IN).is(RELATIONAL_EXPR_NO_IN, b.zeroOrMore(EQUALITY_OPERATOR, RELATIONAL_EXPR_NO_IN)).skipIfOneChild();
    b.rule(EQUALITY_OPERATOR).is(b.firstOf(
      NOTEQUAL2,
      EQUAL3,
      EQUAL2,
      NOTEQUAL1,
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
      b.sequence(SPACING, "<>"),
      word(b, "eq"),
      word(b, "ne")
    ));

    b.rule(BITEWISE_AND_EXPR).is(EQUALITY_EXPR, b.zeroOrMore(AND, EQUALITY_EXPR)).skipIfOneChild();
    b.rule(BITEWISE_AND_EXPR_NO_IN).is(EQUALITY_EXPR_NO_IN, b.zeroOrMore(AND, EQUALITY_EXPR_NO_IN)).skipIfOneChild();

    b.rule(BITEWISE_XOR_EXPR).is(BITEWISE_AND_EXPR, b.zeroOrMore(XOR, BITEWISE_AND_EXPR)).skipIfOneChild();
    b.rule(BITEWISE_XOR_EXPR_NO_IN).is(BITEWISE_AND_EXPR_NO_IN, b.zeroOrMore(XOR, BITEWISE_AND_EXPR_NO_IN)).skipIfOneChild();

    b.rule(BITEWISE_OR_EXPR).is(BITEWISE_XOR_EXPR, b.zeroOrMore(OR, BITEWISE_XOR_EXPR)).skipIfOneChild();
    b.rule(BITEWISE_OR_EXPR_NO_IN).is(BITEWISE_XOR_EXPR_NO_IN, b.zeroOrMore(OR, BITEWISE_XOR_EXPR_NO_IN)).skipIfOneChild();

    b.rule(LOGICAL_AND_EXPR).is(BITEWISE_OR_EXPR, b.zeroOrMore(LOGICAL_AND_OPERATOR, BITEWISE_XOR_EXPR)).skipIfOneChild();
    b.rule(LOGICAL_AND_EXPR_NO_IN).is(BITEWISE_OR_EXPR_NO_IN, b.zeroOrMore(LOGICAL_AND_OPERATOR, BITEWISE_XOR_EXPR_NO_IN)).skipIfOneChild();
    b.rule(LOGICAL_AND_OPERATOR).is(b.firstOf(
      ANDAND,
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
      b.sequence(SPACING, "and", b.nextNot(IDENTIFIER_PART))
    ));

    b.rule(LOGICAL_OR_EXPR).is(LOGICAL_AND_EXPR, b.zeroOrMore(LOGICAL_OR_OPERATOR, LOGICAL_AND_EXPR)).skipIfOneChild();
    b.rule(LOGICAL_OR_EXPR_NO_IN).is(LOGICAL_AND_EXPR_NO_IN, b.zeroOrMore(LOGICAL_OR_OPERATOR, LOGICAL_AND_EXPR_NO_IN)).skipIfOneChild();
    b.rule(LOGICAL_OR_OPERATOR).is(b.firstOf(
      OROR,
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
      b.sequence(SPACING, "or", b.nextNot(IDENTIFIER_PART))
    ));

    // Conditional expression
    b.rule(CONDITIONAL_EXPR).is(LOGICAL_OR_EXPR, b.optional(QUERY, ASSIGNMENT_EXPR, COLON, ASSIGNMENT_EXPR)).skipIfOneChild();
    b.rule(CONDITIONAL_EXPR_NO_IN).is(LOGICAL_OR_EXPR_NO_IN, b.optional(QUERY, ASSIGNMENT_EXPR_NO_IN, COLON, ASSIGNMENT_EXPR_NO_IN)).skipIfOneChild();

    // Non assignment expression
    b.rule(NON_ASSIGNMENT_EXPR).is(LOGICAL_OR_EXPR, b.optional(QUERY, NON_ASSIGNMENT_EXPR, COLON, NON_ASSIGNMENT_EXPR)).skipIfOneChild();
    b.rule(NON_ASSIGNMENT_EXPR_NO_IN).is(LOGICAL_OR_EXPR_NO_IN, b.optional(QUERY, NON_ASSIGNMENT_EXPR_NO_IN, COLON, NON_ASSIGNMENT_EXPR_NO_IN)).skipIfOneChild();

    b.rule(LIST_EXPRESSION).is(ASSIGNMENT_EXPR, b.zeroOrMore(b.sequence(COMMA, ASSIGNMENT_EXPR)));
    b.rule(LIST_EXPRESSION_NO_IN).is(ASSIGNMENT_EXPR_NO_IN, b.zeroOrMore(b.sequence(COMMA, ASSIGNMENT_EXPR_NO_IN)));

    b.rule(TYPE_EXPR).is(b.firstOf(
      STAR,
      b.sequence(/*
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
 */QUALIFIED_IDENTIFIER, b.zeroOrMore(DOT, QUALIFIED_IDENTIFIER), b.optional(TYPE_APPLICATION))
    ));
    b.rule(TYPE_APPLICATION).is(DOT, LT, TYPE_EXPRESSION_LIST, GT);
    b.rule(TYPE_EXPR_NO_IN).is(TYPE_EXPR);

    b.rule(VECTOR_LITERAL_EXPRESSION).is(LT, TYPE_EXPR, GT, BRACKETS);
  }

  private static void statements(LexerlessGrammarBuilder b) {
    b.rule(STATEMENT).is(b.firstOf(
      METADATA_STATEMENT,
      SUPER_STATEMENT,
      BLOCK,
      IF_STATEMENT,
      SWITCH_STATEMENT,
      DO_STATEMENT,
      WHILE_STATEMENT,
      FOR_STATEMENT,
      WITH_STATEMENT,
      CONTINUE_STATEMENT,
      BREAK_STATEMENT,
      RETURN_STATEMENT,
      THROW_STATEMENT,
      TRY_STATEMENT,
      EXPRESSION_STATEMENT,
      LABELED_STATEMENT));

    b.rule(SUB_STATEMENT).is(b.firstOf(
      EMPTY_STATEMENT,
      STATEMENT,
      VARIABLE_DECLARATION_STATEMENT));

    b.rule(EXPRESSION_STATEMENT).is(EXPRESSION, EOS);

    // Not in spec:
    b.rule(METADATA_STATEMENT).is(LBRAKET, ASSIGNMENT_EXPR, RBRAKET);

    b.rule(VARIABLE_DECLARATION_STATEMENT).is(VARIABLE_DEF, EOS);

    b.rule(EMPTY_STATEMENT).is(SEMICOLON);

    b.rule(SUPER_STATEMENT).is(SUPER, ARGUMENTS, EOS);

    b.rule(BLOCK).is(LCURLYBRACE, DIRECTIVES, RCURLYBRACE);

    b.rule(LABELED_STATEMENT).is(IDENTIFIER, COLON, SUB_STATEMENT);

    b.rule(IF_STATEMENT).is(IF, PARENTHESIZED_LIST_EXPR, SUB_STATEMENT, b.optional(ELSE, SUB_STATEMENT));

    b.rule(SWITCH_STATEMENT).is(SWITCH, PARENTHESIZED_LIST_EXPR, LCURLYBRACE, b.zeroOrMore(CASE_ELEMENT), RCURLYBRACE);
    b.rule(CASE_ELEMENT).is(b.oneOrMore(CASE_LABEL), b.zeroOrMore(DIRECTIVE));
    b.rule(CASE_LABEL).is(b.firstOf(DEFAULT, b.sequence(CASE, LIST_EXPRESSION)), COLON);

    b.rule(DO_STATEMENT).is(DO, SUB_STATEMENT, WHILE, PARENTHESIZED_LIST_EXPR, EOS);

    b.rule(WHILE_STATEMENT).is(WHILE, PARENTHESIZED_LIST_EXPR, SUB_STATEMENT);

    b.rule(FOR_STATEMENT).is(b.firstOf(
      b.sequence(FOR, LPARENTHESIS, b.optional(FOR_INITIALISER), SEMICOLON, b.optional(LIST_EXPRESSION), SEMICOLON, b.optional(LIST_EXPRESSION), RPARENTHESIS, SUB_STATEMENT),
      b.sequence(FOR, LPARENTHESIS, FOR_IN_BINDING, IN, LIST_EXPRESSION, RPARENTHESIS, SUB_STATEMENT),
      b.sequence(FOR, b.sequence(/*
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
 */ SPACING_NO_LB, NEXT_NOT_LB, EACH, LPARENTHESIS, FOR_IN_BINDING, IN, LIST_EXPRESSION, RPARENTHESIS, SUB_STATEMENT))));
    b.rule(FOR_INITIALISER).is(b.firstOf(LIST_EXPRESSION_NO_IN, VARIABLE_DEF_NO_IN));
    b.rule(FOR_IN_BINDING).is(b.firstOf(
      b.sequence(VARIABLE_DEF_KIND, VARIABLE_BINDING_NO_IN),
      POSTFIX_EXPR));

    b.rule(CONTINUE_STATEMENT).is(CONTINUE, b.firstOf(
      b.sequence(/*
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
 */ SPACING_NO_LB, NEXT_NOT_LB, IDENTIFIER, EOS),
      EOS_NO_LB));

    b.rule(BREAK_STATEMENT).is(BREAK, b.firstOf(
      b.sequence(/*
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
 */ SPACING_NO_LB, NEXT_NOT_LB, IDENTIFIER, EOS),
      EOS_NO_LB));

    b.rule(WITH_STATEMENT).is(WITH, PARENTHESIZED_LIST_EXPR, SUB_STATEMENT);

    b.rule(RETURN_STATEMENT).is(RETURN, b.firstOf(
      b.sequence(/*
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
 */ SPACING_NO_LB, NEXT_NOT_LB, LIST_EXPRESSION, EOS),
      EOS_NO_LB));

    b.rule(THROW_STATEMENT).is(THROW, b.firstOf(
      b.sequence(/*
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
 */ SPACING_NO_LB, NEXT_NOT_LB, LIST_EXPRESSION, EOS),
      EOS_NO_LB));

    b.rule(TRY_STATEMENT).is(TRY, BLOCK, b.firstOf(
      b.sequence(CATCH_CLAUSES, b.optional(FINALLY, BLOCK)),
      b.sequence(FINALLY, BLOCK)
    ));
    b.rule(CATCH_CLAUSES).is(CATCH_CLAUSE, b.zeroOrMore(CATCH_CLAUSE));
    b.rule(CATCH_CLAUSE).is(CATCH, LPARENTHESIS, PARAMETER, RPARENTHESIS, BLOCK);

    b.rule(EXPRESSION).is(b.nextNot(b.firstOf(FUNCTION, LCURLYBRACE)), LIST_EXPRESSION);
  }

  private static void directives(LexerlessGrammarBuilder b) {
    b.rule(DIRECTIVE).is(b.firstOf(
      CONFIG_CONDITION,
      EMPTY_STATEMENT,
      ANNOTABLE_DIRECTIVE,
      STATEMENT,
      DEFAULT_XML_NAMESPACE_DIRECTIVE,
      b.sequence(ATTRIBUTES, /*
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
 */ SPACING_NO_LB, NEXT_NOT_LB, ANNOTABLE_DIRECTIVE),
      b.sequence(INCLUDE_DIRECTIVE, /*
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
 */ EOS_NO_LB),
      b.sequence(IMPORT_DIRECTIVE, /*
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
 */ EOS_NO_LB),
      b.sequence(USE_DIRECTIVE, /*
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
 */ EOS_NO_LB)));

    b.rule(CONFIG_CONDITION).is(IDENTIFIER, DOUBLE_COLON, IDENTIFIER, LCURLYBRACE, DIRECTIVES, RCURLYBRACE);

    b.rule(ANNOTABLE_DIRECTIVE).is(b.firstOf(
      VARIABLE_DECLARATION_STATEMENT,
      FUNCTION_DEF,
      CLASS_DEF,
      INTERFACE_DEF,
      NAMESPACE_DEF));

    b.rule(DIRECTIVES).is(b.zeroOrMore(DIRECTIVE));

    b.rule(ATTRIBUTES).is(b.oneOrMore(ATTRIBUTE));
    b.rule(ATTRIBUTE_COMBINATION).is(ATTRIBUTE, /*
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
 */ SPACING_NO_LB, NEXT_NOT_LB, ATTRIBUTES);
    b.rule(ATTRIBUTE).is(b.firstOf(
      b.sequence(/*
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
 */b.nextNot(NAMESPACE), ATTRIBUTE_EXPR),
      RESERVED_NAMESPACE,
      b.sequence(LBRAKET, ASSIGNMENT_EXPR, RBRAKET)));
    b.rule(ATTRIBUTE_EXPR).is(IDENTIFIER, b.zeroOrMore(PROPERTY_OPERATOR));

    b.rule(IMPORT_DIRECTIVE).is(IMPORT, PACKAGE_NAME, b.optional(DOT, STAR));

    b.rule(INCLUDE_DIRECTIVE).is(INCLUDE, /*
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
 */ SPACING_NO_LB, NEXT_NOT_LB, STRING);

    b.rule(USE_DIRECTIVE).is(USE, NAMESPACE, LIST_EXPRESSION);

    b.rule(DEFAULT_XML_NAMESPACE_DIRECTIVE).is(DEFAULT, /*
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
 */ SPACING_NO_LB, NEXT_NOT_LB, XML,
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
 */ SPACING_NO_LB, NEXT_NOT_LB, NAMESPACE, EQUAL1, NON_ASSIGNMENT_EXPR, EOS);
  }

  private static void definitions(LexerlessGrammarBuilder b) {
    b.rule(VARIABLE_DEF).is(VARIABLE_DEF_KIND, VARIABLE_BINDING_LIST);
    b.rule(VARIABLE_DEF_NO_IN).is(VARIABLE_DEF_KIND, VARIABLE_BINDING_LIST_NO_IN);

    b.rule(VARIABLE_DEF_KIND).is(b.firstOf(VAR, CONST));

    b.rule(VARIABLE_BINDING_LIST).is(VARIABLE_BINDING, b.zeroOrMore(COMMA, VARIABLE_BINDING));
    b.rule(VARIABLE_BINDING_LIST_NO_IN).is(VARIABLE_BINDING_NO_IN, b.zeroOrMore(COMMA, VARIABLE_BINDING_NO_IN));

    b.rule(VARIABLE_BINDING).is(TYPED_IDENTIFIER, b.optional(VARIABLE_INITIALISATION));
    b.rule(VARIABLE_BINDING_NO_IN).is(TYPED_IDENTIFIER_NO_IN, b.optional(VARIABLE_INITIALISATION_NO_IN));

    b.rule(VARIABLE_INITIALISATION).is(EQUAL1, VARIABLE_INITIALISER);
    b.rule(VARIABLE_INITIALISATION_NO_IN).is(EQUAL1, VARIABLE_INITIALISER_NO_IN);

    b.rule(VARIABLE_INITIALISER).is(b.firstOf(
      ASSIGNMENT_EXPR,
      ATTRIBUTE_COMBINATION));
    b.rule(VARIABLE_INITIALISER_NO_IN).is(b.firstOf(
      ASSIGNMENT_EXPR_NO_IN,
      ATTRIBUTE_COMBINATION));

    b.rule(TYPED_IDENTIFIER).is(b.firstOf(
      b.sequence(IDENTIFIER, COLON, TYPE_EXPR),
      IDENTIFIER));
    b.rule(TYPED_IDENTIFIER_NO_IN).is(b.firstOf(
      b.sequence(IDENTIFIER, COLON, TYPE_EXPR_NO_IN),
      IDENTIFIER));

    b.rule(FUNCTION_DEF).is(FUNCTION, FUNCTION_NAME, FUNCTION_COMMON);
    b.rule(FUNCTION_NAME).is(b.firstOf(
      b.sequence(GET, /*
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
 */ SPACING_NO_LB, NEXT_NOT_LB, IDENTIFIER),
      b.sequence(SET, /*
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
 */ SPACING_NO_LB, NEXT_NOT_LB, IDENTIFIER),
      IDENTIFIER));

    b.rule(FUNCTION_COMMON).is(b.firstOf(
      b.sequence(FUNCTION_SIGNATURE, BLOCK),
      b.sequence(FUNCTION_SIGNATURE, EOS)));

    b.rule(FUNCTION_SIGNATURE).is(b.sequence(LPARENTHESIS, b.optional(PARAMETERS), RPARENTHESIS, b.optional(RESULT_TYPE)));

    b.rule(PARAMETERS).is(b.firstOf(
      b.sequence(PARAMETER, b.zeroOrMore(COMMA, PARAMETER), b.optional(COMMA, REST_PARAMETERS)),
      REST_PARAMETERS
    ));

    b.rule(PARAMETER).is(b.firstOf(
      b.sequence(TYPED_IDENTIFIER, EQUAL1, ASSIGNMENT_EXPR),
      TYPED_IDENTIFIER));

    b.rule(REST_PARAMETERS).is(b.firstOf(
      b.sequence(TRIPLE_DOTS, TYPED_IDENTIFIER),
      TRIPLE_DOTS));

    b.rule(RESULT_TYPE).is(COLON, b.firstOf(VOID, TYPE_EXPR));

    b.rule(CLASS_DEF).is(CLASS, CLASS_NAME, b.optional(INHERITENCE), BLOCK);
    b.rule(CLASS_NAME).is(CLASS_IDENTIFIERS);
    b.rule(CLASS_IDENTIFIERS).is(IDENTIFIER, b.zeroOrMore(b.sequence(DOT, IDENTIFIER)));
    b.rule(INHERITENCE).is(b.firstOf(
      b.sequence(IMPLEMENTS, TYPE_EXPRESSION_LIST),
      b.sequence(EXTENDS, TYPE_EXPR, IMPLEMENTS, TYPE_EXPRESSION_LIST),
      b.sequence(EXTENDS, TYPE_EXPR)));

    b.rule(TYPE_EXPRESSION_LIST).is(TYPE_EXPR, b.zeroOrMore(b.sequence(COMMA, TYPE_EXPR)));

    b.rule(INTERFACE_DEF).is(INTERFACE, CLASS_NAME, b.optional(EXTENDS_LIST), BLOCK);
    b.rule(EXTENDS_LIST).is(EXTENDS, TYPE_EXPRESSION_LIST);

    b.rule(PACKAGE_DEF).is(PACKAGE, b.optional(PACKAGE_NAME), BLOCK);
    b.rule(PACKAGE_NAME).is(IDENTIFIER, b.zeroOrMore(DOT, IDENTIFIER));

    b.rule(NAMESPACE_DEF).is(NAMESPACE, NAMESPACE_BINDING, EOS);
    b.rule(NAMESPACE_BINDING).is(IDENTIFIER, b.optional(NAMESPACE_INITIALISATION));
    b.rule(NAMESPACE_INITIALISATION).is(EQUAL1, ASSIGNMENT_EXPR);

    b.rule(PROGRAM).is(
      b.firstOf(
        COBOL_PROGRAM,
        b.sequence(PACKAGE_DEF, PROGRAM),
        DIRECTIVES),
      SPACING,
      b.endOfInput());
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
  private static void cobolStatements(LexerlessGrammarBuilder b) {
    // COBOL Intrinsic Function Call
    // Function name must be tried BEFORE COBOL_IDENTIFIER since names like ABS, LENGTH
    // are also keywords and would be blocked by COBOL_IDENTIFIER's nextNot guard.
    b.rule(INTRINSIC_FUNCTION_CALL).is(
      FUNCTION,
      b.firstOf(
        FUNCTION_ABS, FUNCTION_ACOS, FUNCTION_ANNUITY, FUNCTION_ASIN, FUNCTION_ATAN,
        FUNCTION_CHAR, FUNCTION_CHAR_NATIONAL, FUNCTION_CONVERT_TO_DISPLAY,
        FUNCTION_CONVERT_TO_NATIONAL, FUNCTION_COS, FUNCTION_CURRENT_DATE,
        FUNCTION_DATE_OF_INTEGER, FUNCTION_DAY_OF_INTEGER, FUNCTION_DIV,
        FUNCTION_EXP, FUNCTION_FACTORIAL, FUNCTION_FIRSTONE, FUNCTION_FORMATTED_SIZE,
        FUNCTION_LINENUMBER, FUNCTION_INTEGER_OF_DATE, FUNCTION_INTEGER_OF_DAY,
        FUNCTION_INTEGER_OF_TIME, FUNCTION_INTEGER_PART, FUNCTION_INTEGER,
        FUNCTION_LENGTH_AN, FUNCTION_LENGTH, FUNCTION_LOG10, FUNCTION_LOG,
        FUNCTION_LOWER_CASE, FUNCTION_MAX, FUNCTION_MEAN, FUNCTION_MEDIAN,
        FUNCTION_MIDRANGE, FUNCTION_MIN, FUNCTION_MOD, FUNCTION_NUMVAL_C,
        FUNCTION_NUMVAL, FUNCTION_ONES, FUNCTION_ORD_MAX, FUNCTION_ORD_MIN,
        FUNCTION_ORD, FUNCTION_PRESENT_VALUE, FUNCTION_RANDOM, FUNCTION_RANGE,
        FUNCTION_REM, FUNCTION_REVERSE, FUNCTION_SIGN, FUNCTION_SIN, FUNCTION_SQRT,
        FUNCTION_STANDARD_DEVIATION, FUNCTION_SUM, FUNCTION_TAN,
        FUNCTION_TIME_OF_INTEGER, FUNCTION_UPPER_CASE, FUNCTION_VARIANCE,
        FUNCTION_VERSION_OF, FUNCTION_WHEN_COMPILED,
        COBOL_IDENTIFIER
      ),
      b.optional(LPARENTHESIS, b.optional(COBOL_FUNCTION_ARGS), RPARENTHESIS)
    );

    // Function arguments - space or comma separated identifiers/expressions
    b.rule(COBOL_FUNCTION_ARGS).is(
      ASSIGNMENT_EXPR,
      b.zeroOrMore(b.firstOf(
        b.sequence(COMMA, ASSIGNMENT_EXPR),
        ASSIGNMENT_EXPR
      ))
    );

    // COBOL program structure with proper hierarchical divisions
    b.rule(COBOL_PROGRAM).is(
      IDENTIFICATION_DIVISION,
      b.optional(ENVIRONMENT_DIVISION),
      b.optional(DATA_DIVISION),
      b.optional(PROCEDURE_DIVISION)
    );

    // IDENTIFICATION DIVISION with DOT attached
    b.rule(IDENTIFICATION_DIVISION).is(
      IDENTIFICATION, DIVISION, DOT,
      b.optional(PROGRAM_ID_PARAGRAPH)
    );

    // PROGRAM-ID paragraph: PROGRAM-ID. identifier.
    b.rule(PROGRAM_ID_PARAGRAPH).is(
      PROGRAM_ID, DOT, COBOL_IDENTIFIER, DOT
    );

    // COBOL identifier — blocks structural keywords so they are not consumed as variable/paragraph names.
    // Allows single-character names (e.g. N, I) as used in Unisys COBOL programs like FACTORIAL.
    b.rule(COBOL_IDENTIFIER).is(
      SPACING,
      b.nextNot(b.regexp("(?i)(?:IDENTIFICATION|DIVISION|PROGRAM-ID|ENVIRONMENT|DATA|WORKING-STORAGE|SECTION|DECLARATIVES|END-DECLARATIVES|PROCEDURE|PERFORM|VARYING|UNTIL|END-PERFORM|IF|THEN|ELSE|END-IF|DISPLAY|ACCEPT|ADD|SUBTRACT|MULTIPLY|DIVIDE|COMPUTE|MOVE|STOP|RUN|PIC|PICTURE|VALUE|FUNCTION|TO|FROM|GIVING|REMAINDER|BY)(?![a-zA-Z0-9_-])")),
      b.regexp("[a-zA-Z][a-zA-Z0-9_-]*")
    );

    // SECTION_NAME — an identifier used specifically as a section or paragraph label.
    // Unlike COBOL_IDENTIFIER it does NOT block SECTION (since it IS followed by SECTION),
    // but it still blocks all other structural division/statement keywords.
    b.rule(SECTION_NAME).is(
      SPACING,
      b.nextNot(b.regexp("(?i)(?:IDENTIFICATION|DIVISION|PROGRAM-ID|ENVIRONMENT|DATA|WORKING-STORAGE|DECLARATIVES|END-DECLARATIVES|PROCEDURE|PERFORM|VARYING|UNTIL|END-PERFORM|IF|THEN|ELSE|END-IF|DISPLAY|ACCEPT|ADD|SUBTRACT|MULTIPLY|DIVIDE|COMPUTE|MOVE|STOP|RUN|PIC|PICTURE|VALUE|FUNCTION|TO|FROM|GIVING|REMAINDER|BY)(?![a-zA-Z0-9_-])")),
      b.regexp("[a-zA-Z][a-zA-Z0-9_-]*")
    );

    // ENVIRONMENT DIVISION with DOT attached
    b.rule(ENVIRONMENT_DIVISION).is(
      ENVIRONMENT, DIVISION, DOT
    );

    // DATA DIVISION with DOT attached and optional working storage section
    b.rule(DATA_DIVISION).is(
      DATA, DIVISION, DOT,
      b.optional(WORKING_STORAGE_SECTION)
    );

    // WORKING-STORAGE SECTION - require one or more data declarations
    b.rule(WORKING_STORAGE_SECTION).is(
      WORKING_STORAGE, SECTION, DOT,
      b.oneOrMore(DATA_DECLARATION)
    );

    // COBOL data declaration: LEVEL_NUMBER COBOL_IDENTIFIER [PIC <picture>] [VALUE <number|string|function>] .
    b.rule(DATA_DECLARATION).is(
      LEVEL_NUMBER,
      COBOL_IDENTIFIER,
      b.optional(PIC_CLAUSE),
      b.optional(b.sequence(VALUE, b.firstOf(NUMBER, STRING, INTRINSIC_FUNCTION_CALL))),
      DOT
    );

    // Level number node - allow 01, 05, 10, etc. with spacing before number
    b.rule(LEVEL_NUMBER).is(
      SPACING, b.regexp("(?:0[1-9]|[1-9][0-9]?)")
    );

    // PIC clause groups PIC keyword and picture string (e.g. PIC 9, PIC 9(2), PIC S9(5)V99)
    b.rule(PIC_CLAUSE).is(
      PIC, SPACING, PICTURE_STRING
    );

    // Picture string node - supports patterns like 9, 9(5), A(20), X(10), S9(5)V99
    b.rule(PICTURE_STRING).is(
      SPACING, b.regexp("[AXS9V0-9()]+")
    );

    // PROCEDURE DIVISION
    // Structure:
    //   PROCEDURE DIVISION.
    //     [DECLARATIVES. ... END DECLARATIVES.]   (optional)
    //     { section-name SECTION. [paragraph...] }*  (sections)
    //     { paragraph-name. statement+ }*             (unsectioned paragraphs)
    //
    // Sections are tried first via a lookahead: if the next two tokens are
    // <name> SECTION then it is a PROCEDURE_SECTION, otherwise a PARAGRAPH.
    b.rule(PROCEDURE_DIVISION).is(
      PROCEDURE, DIVISION, DOT,
      b.optional(DECLARATIVES_BLOCK),
      b.zeroOrMore(
        b.firstOf(
          // Lookahead: <name> SECTION → parse as section
          b.sequence(
            b.next(SECTION_NAME, SECTION),
            PROCEDURE_SECTION
          ),
          // Otherwise: paragraph or bare statement
          PARAGRAPH,
          COBOL_STATEMENT
        )
      )
    );

    // DECLARATIVES block:
    //   DECLARATIVES.
    //     section-name SECTION. [USE ...] paragraph*
    //   END DECLARATIVES.
    b.rule(DECLARATIVES_BLOCK).is(
      b.sequence(SPACING, b.regexp("(?i)DECLARATIVES"), b.nextNot(b.regexp("[a-zA-Z0-9_-]"))),
      DOT,
      b.oneOrMore(DECLARATIVES_SECTION),
      b.sequence(SPACING, b.regexp("(?i)END")),
      b.sequence(SPACING, b.regexp("(?i)DECLARATIVES"), b.nextNot(b.regexp("[a-zA-Z0-9_-]"))),
      DOT
    );

    // A single section inside DECLARATIVES:
    //   section-name SECTION.
    //     [USE statement.]
    //     paragraph*
    b.rule(DECLARATIVES_SECTION).is(
      b.next(SECTION_NAME, SECTION),
      SECTION_NAME, SECTION, DOT,
      b.zeroOrMore(COBOL_STATEMENT),
      b.zeroOrMore(PARAGRAPH)
    );

    // PROCEDURE SECTION — section-name SECTION. followed by zero or more paragraphs/statements.
    // Uses SECTION_NAME (not COBOL_IDENTIFIER) so that the word before SECTION is not
    // blocked by the COBOL_IDENTIFIER keyword guard.
    b.rule(PROCEDURE_SECTION).is(
      SECTION_NAME, SECTION, DOT,
      b.zeroOrMore(
        b.firstOf(
          // Nested section starts a new PROCEDURE_SECTION — stop consuming
          b.sequence(b.nextNot(b.next(SECTION_NAME, SECTION)), PARAGRAPH),
          COBOL_STATEMENT
        )
      )
    );

    // COBOL paragraph — paragraph-name DOT followed by one or more statements.
    // Uses COBOL_IDENTIFIER so that structural keywords (SECTION, DIVISION, etc.)
    // cannot be mistaken for paragraph names.
    b.rule(PARAGRAPH).is(
      COBOL_IDENTIFIER, DOT,
      b.oneOrMore(COBOL_STATEMENT)
    );

    // Statement list containing one or more statements
    b.rule(STATEMENT_LIST).is(
      b.oneOrMore(COBOL_STATEMENT)
    );

    // Simple COBOL expression elements (identifier, number, string or intrinsic call)
    b.rule(COBOL_SIMPLE_EXPR).is(b.firstOf(COBOL_IDENTIFIER, NUMBER, STRING, INTRINSIC_FUNCTION_CALL));

    // Comparison expression used by COBOL constructs (e.g. NUM >= LIMIT, TIMER = 0)
    // GE/LE must be tried before GT/LT to avoid > matching before >=
    b.rule(COBOL_COMPARISON_EXPR).is(COBOL_SIMPLE_EXPR, b.optional(b.firstOf(GE, LE, GT, LT, EQUAL1, NOTEQUAL), COBOL_SIMPLE_EXPR));

    // COBOL statement types
    b.rule(PERFORM_STATEMENT).is(
      PERFORM, b.firstOf(
        // PERFORM VARYING I FROM start BY step UNTIL cond ... END-PERFORM
        // Unisys / mainframe iterating PERFORM
        b.sequence(
          VARYING,
          COBOL_IDENTIFIER,                                    // loop variable
          FROM, b.firstOf(COBOL_IDENTIFIER, NUMBER),          // initial value
          BY,   b.firstOf(COBOL_IDENTIFIER, NUMBER),          // increment
          UNTIL, COBOL_COMPARISON_EXPR,                       // termination condition
          b.zeroOrMore(b.firstOf(COBOL_IF_STATEMENT, COMPUTE_STATEMENT, SUBTRACT_STATEMENT,
            DISPLAY_STATEMENT, ADD_STATEMENT, MOVE_STATEMENT, ACCEPT_STATEMENT, MULTIPLY_STATEMENT)),
          END_PERFORM, b.optional(DOT)
        ),
        // PERFORM UNTIL cond ... END-PERFORM  (inline block)
        b.sequence(
          UNTIL,
          COBOL_COMPARISON_EXPR,
          b.zeroOrMore(b.firstOf(COBOL_IF_STATEMENT, COMPUTE_STATEMENT, SUBTRACT_STATEMENT,
            DISPLAY_STATEMENT, ADD_STATEMENT, MOVE_STATEMENT, ACCEPT_STATEMENT, MULTIPLY_STATEMENT)),
          END_PERFORM, b.optional(DOT)
        ),
        // PERFORM paragraph-name [UNTIL cond] [.]
        b.sequence(COBOL_IDENTIFIER, b.optional(UNTIL, COBOL_COMPARISON_EXPR), b.optional(DOT))
      ));

    b.rule(COBOL_STATEMENT).is(b.firstOf(
      PERFORM_STATEMENT,
      COBOL_IF_STATEMENT,
      COMPUTE_STATEMENT,
      SUBTRACT_STATEMENT,
      MULTIPLY_STATEMENT,
      DIVIDE_STATEMENT,
      MOVE_STATEMENT,
      DISPLAY_STATEMENT,
      ACCEPT_STATEMENT,
      ADD_STATEMENT,
      STOP_STATEMENT
    ));

    // COBOL IF statement — supports optional THEN keyword (Unisys/mainframe style),
    // nested IFs, and END-IF terminator.
    b.rule(COBOL_IF_STATEMENT).is(
      IF, COBOL_COMPARISON_EXPR,
      b.optional(THEN),
      b.zeroOrMore(
        b.sequence(b.nextNot(ELSE), b.nextNot(END_IF), COBOL_STATEMENT)
      ),
      b.optional(
        ELSE,
        b.zeroOrMore(
          b.sequence(b.nextNot(END_IF), COBOL_STATEMENT)
        )
      ),
      END_IF, b.optional(DOT)
    );

    // MULTIPLY statement — two forms:
    //   MULTIPLY A BY B GIVING C   (result in C, A and B unchanged)
    //   MULTIPLY A BY B            (result stored back in B — Unisys / standard COBOL)
    b.rule(MULTIPLY_STATEMENT).is(
      MULTIPLY,
      b.firstOf(COBOL_IDENTIFIER, NUMBER),
      BY,
      COBOL_IDENTIFIER,
      b.optional(GIVING, COBOL_IDENTIFIER),
      b.optional(DOT)
    );

    // DIVIDE statement with optional DOT
    b.rule(DIVIDE_STATEMENT).is(
      DIVIDE, COBOL_IDENTIFIER, BY, b.firstOf(COBOL_IDENTIFIER, NUMBER),
      GIVING, COBOL_IDENTIFIER, REMAINDER, COBOL_IDENTIFIER, b.optional(DOT)
    );

    // MOVE statement with optional DOT
    b.rule(MOVE_STATEMENT).is(
      MOVE, b.firstOf(INTRINSIC_FUNCTION_CALL, NUMBER, STRING, COBOL_IDENTIFIER), TO, COBOL_IDENTIFIER, b.optional(DOT)
    );

    // DISPLAY statement with optional DOT
    b.rule(DISPLAY_STATEMENT).is(
      DISPLAY, DISPLAY_ARGS, b.optional(DOT)
    );

    // Display arguments - one or more items separated by spaces
    b.rule(DISPLAY_ARGS).is(
      b.firstOf(INTRINSIC_FUNCTION_CALL, STRING, COBOL_IDENTIFIER, NUMBER),
      b.zeroOrMore(b.firstOf(INTRINSIC_FUNCTION_CALL, STRING, COBOL_IDENTIFIER, NUMBER))
    );

    // ACCEPT statement with optional DOT
    b.rule(ACCEPT_STATEMENT).is(
      ACCEPT, COBOL_IDENTIFIER, b.optional(DOT)
    );

    // ADD statement: ADD <id|num> TO <id> [GIVING <id>] [.]
    b.rule(ADD_STATEMENT).is(
      ADD, b.firstOf(COBOL_IDENTIFIER, NUMBER), TO, COBOL_IDENTIFIER,
      b.optional(GIVING, COBOL_IDENTIFIER), b.optional(DOT)
    );

    // COMPUTE statement: COMPUTE <id> = <arithmetic-expr> [.]
    b.rule(COMPUTE_STATEMENT).is(
      COMPUTE,
      COBOL_IDENTIFIER, EQUAL1,
      COBOL_SIMPLE_EXPR,
      b.zeroOrMore(b.firstOf(STAR, DIV, PLUS, MINUS), COBOL_SIMPLE_EXPR),
      b.optional(DOT)
    );

    // SUBTRACT statement: SUBTRACT <id|num> FROM <id> [.]
    b.rule(SUBTRACT_STATEMENT).is(
      SUBTRACT,
      b.firstOf(COBOL_IDENTIFIER, NUMBER), FROM,
      COBOL_IDENTIFIER, b.optional(DOT)
    );

    // STOP RUN statement — dot is required as statement terminator
    b.rule(STOP_STATEMENT).is(
      STOP, RUN, DOT
    );
  }

  private static void xml(LexerlessGrammarBuilder b) {
    b.rule(XML_INITIALISER).is(b.firstOf(
      XML_MARKUP,
      XML_ELEMENT,
      b.sequence(LT, GT, XML_ELEMENT_CONTENT, LT, DIV, GT)));

    b.rule(XML_ELEMENT).is(b.firstOf(
      b.sequence(LT, XML_TAG_CONTENT, b.optional(XML_WHITESPACE), DIV, GT),
      b.sequence(LT, XML_TAG_CONTENT, b.optional(XML_WHITESPACE), XML_ELEMENT_CONTENT, LT, DIV, XML_TAG_NAME, b.optional(XML_WHITESPACE), GT)));

    b.rule(XML_TAG_CONTENT).is(XML_TAG_NAME, XML_ATTRIBUTES);

    b.rule(XML_TAG_NAME).is(b.firstOf(
      b.sequence(LCURLYBRACE, EXPRESSION, RCURLYBRACE),
      XML_NAME));

    b.rule(XML_ATTRIBUTES).is(b.optional(b.firstOf(
      b.sequence(XML_ATTRIBUTE, XML_ATTRIBUTES),
      b.sequence(XML_WHITESPACE, LCURLYBRACE, EXPRESSION, RCURLYBRACE))));

    b.rule(XML_ATTRIBUTE).is(b.firstOf(
      b.sequence(b.zeroOrMore(XML_WHITESPACE), XML_NAME,
        b.zeroOrMore(XML_WHITESPACE), EQUAL1, b.zeroOrMore(XML_WHITESPACE),
        LCURLYBRACE, EXPRESSION, RCURLYBRACE),
      b.sequence(b.zeroOrMore(XML_WHITESPACE), XML_NAME,
        b.zeroOrMore(XML_WHITESPACE), EQUAL1, b.zeroOrMore(XML_WHITESPACE),
        XML_ATTRIBUTE_VALUE)));

    b.rule(XML_ELEMENT_CONTENT).is(b.optional(
      b.firstOf(
        b.sequence(LCURLYBRACE, EXPRESSION, RCURLYBRACE, XML_ELEMENT_CONTENT),
        b.sequence(XML_MARKUP, XML_ELEMENT_CONTENT),
        b.sequence(XML_TEXT, XML_ELEMENT_CONTENT),
        b.sequence(XML_ELEMENT, XML_ELEMENT_CONTENT)
      )));

    b.rule(XML_MARKUP).is(b.firstOf(
      XML_COMMENT,
      XML_CDATA,
      XML_PI));

    b.rule(XML_COMMENT).is(SPACING, b.regexp("<!--(?:(?!--)[\\s\\S])*?-->"));
    b.rule(XML_CDATA).is(SPACING, b.regexp("<!\\[CDATA\\[(?:(?!]])[\\s\\S])*?]]>"));
    b.rule(XML_PI).is(SPACING, b.regexp("<\\?(?:(?!\\?>)[\\s\\S])*?\\?>"));
    b.rule(XML_TEXT).is(SPACING, b.regexp("[^{<]++"));
    b.rule(XML_NAME).is(SPACING, b.regexp("[" + UNICODE_LETTER + "_:" + "]" + "[" + UNICODE_LETTER + UNICODE_DIGIT + "\\.\\-_:" + "]*"));
    b.rule(XML_ATTRIBUTE_VALUE).is(b.regexp("(\"([^\"]*[//s//S]*)\")|(\'([^\']*[//s//S]*)\')"));
    b.rule(XML_WHITESPACE).is(b.regexp("[ \\t\\r\\n]+"));
  }

  private static void keywords(LexerlessGrammarBuilder b) {
    for (CobolKeyword k : CobolKeyword.values()) {
      b.rule(k).is(SPACING, b.regexp("(?i)" + k.getValue()), b.nextNot(b.regexp("[a-zA-Z0-9_-]"))); 
    }

    List<CobolKeyword> keywords = CobolKeyword.keywords();
    Object[] rest = new Object[keywords.size() - 2];
    for (int i = 2; i < keywords.size(); i++) {
      rest[i - 2] = keywords.get(i);
    }
    b.rule(KEYWORDS).is(b.firstOf(keywords.get(0), keywords.get(1), rest));
  }

  // COBOL punctuators — longer operators MUST come before shorter ones
  // so >= is tried before >, <= before <, <> before <
  private static void punctuators(LexerlessGrammarBuilder b) {
    // Multi-char first to avoid shorter match winning
    b.rule(GE).is(SPACING, ">=");
    b.rule(LE).is(SPACING, "<=");
    b.rule(NOTEQUAL).is(SPACING, "<>");
    // Single-char
    b.rule(GT).is(SPACING, ">");
    b.rule(LT).is(SPACING, "<");
    b.rule(EQUAL).is(SPACING, "=");
    b.rule(DOT).is(SPACING, ".");
    b.rule(COMMA).is(SPACING, ",");
    b.rule(SEMICOLON).is(SPACING, ";");
    b.rule(COLON).is(SPACING, ":");
    b.rule(LPARENTHESIS).is(SPACING, "(");
    b.rule(RPARENTHESIS).is(SPACING, ")");
    b.rule(PLUS).is(SPACING, "+");
    b.rule(MINUS).is(SPACING, "-");
    b.rule(STAR).is(SPACING, "*");
    b.rule(DIV).is(SPACING, "/");
    b.rule(AMPERSAND).is(SPACING, "&");
    b.rule(PIPE).is(SPACING, "|");
    // RCURLYBRACE and LCURLYBRACE are inline string constants, not GrammarRuleKey
  }

  // Language-specific punctuators mapped to inline strings or COBOL equivalents
  private static final Object EQUAL1 = EQUAL;
  private static final Object DOUBLE_COLON = "::"; 
  private static final Object AT_SIGN = "@";
  private static final Object LBRAKET = "[";
  private static final Object RBRAKET = "]";
  private static final Object LCURLYBRACE = "{";
  private static final Object RCURLYBRACE = "}";
  private static final Object DOUBLE_DOT = "..";
  private static final Object DOUBLE_PLUS = "++";
  private static final Object DOUBLE_MINUS = "--";
  private static final Object NOT = "!";
  private static final Object EQUAL2 = "==";
  private static final Object EQUAL3 = "===";
  private static final Object NOTEQUAL1 = NOTEQUAL;
  private static final Object NOTEQUAL2 = "!==";
  private static final Object SL = "<<";
  private static final Object SR = ">>";
  private static final Object SR2 = ">>>";
  private static final Object STAR_EQU = "*=";
  private static final Object DIV_EQU = "/=";
  private static final Object MOD = "%";
  private static final Object MOD_EQU = "%=";
  private static final Object PLUS_EQU = "+=";
  private static final Object MINUS_EQU = "-=";
  private static final Object SL_EQU = "<<=";
  private static final Object SR_EQU = ">>=";
  private static final Object SR_EQU2 = ">>>=";
  private static final Object AND = AMPERSAND;
  private static final Object AND_EQU = "&=";
  private static final Object XOR = "^";
  private static final Object XOR_EQU = "^=";
  private static final Object OR = PIPE;
  private static final Object OR_EQU = "|=";
  private static final Object ANDAND = "&&";
  private static final Object ANDAND_EQU = "&&=";
  private static final Object XORXOR_EQU = "^^=";
  private static final Object OROR = "||";
  private static final Object OROR_EQU = "||=";
  private static final Object QUERY = "?";
  private static final Object TILD = "~";
  private static final Object TRIPLE_DOTS = "...";

  private static Object word(LexerlessGrammarBuilder b, String word) {
    return b.sequence(SPACING, word, b.nextNot(IDENTIFIER_PART));
  }

}
