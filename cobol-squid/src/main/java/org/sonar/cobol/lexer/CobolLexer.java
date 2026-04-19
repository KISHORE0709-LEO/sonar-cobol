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
package org.sonar.cobol.lexer;

import com.sonar.sslr.api.GenericTokenType;
import com.sonar.sslr.impl.Lexer;
import com.sonar.sslr.impl.channel.BlackHoleChannel;
import com.sonar.sslr.impl.channel.IdentifierAndKeywordChannel;
import com.sonar.sslr.impl.channel.PunctuatorChannel;
import com.sonar.sslr.impl.channel.UnknownCharacterChannel;
import java.nio.charset.Charset;
import org.sonar.cobol.api.CobolKeyword;
import org.sonar.cobol.api.CobolPunctuator;
import org.sonar.cobol.api.CobolTokenType;
import org.sonar.sslr.channel.Channel;
import org.sonar.sslr.channel.CodeReader;

import static com.sonar.sslr.impl.channel.RegexpChannelBuilder.commentRegexp;
import static com.sonar.sslr.impl.channel.RegexpChannelBuilder.regexp;

public final class CobolLexer {

  private CobolLexer() {}

  public static Lexer create(Charset charset) {
    return Lexer.builder()
      .withCharset(charset)
      .withFailIfNoChannelToConsumeOneCharacter(false)
      .withChannel(new BomCharacterChannel())
      .withChannel(new BlackHoleChannel("\\s++"))
      // COBOL line comments start with *> or * in column 7
      .withChannel(commentRegexp("\\*>[^\\n\\r]*+"))
      // String literals
      .withChannel(regexp(GenericTokenType.LITERAL, "\"([^\"\\\\]*+(\\\\[\\s\\S])?+)*+\""))
      .withChannel(regexp(GenericTokenType.LITERAL, "'([^'\\\\]*+(\\\\[\\s\\S])?+)*+'"))
      // Numbers
      .withChannel(regexp(CobolTokenType.NUMERIC_LITERAL, "[0-9]++\\.([0-9]++)?+"))
      .withChannel(regexp(CobolTokenType.NUMERIC_LITERAL, "[0-9]++"))
      .withChannel(new IdentifierAndKeywordChannel("[a-zA-Z][a-zA-Z0-9_-]*+", false, CobolKeyword.values()))
      .withChannel(new PunctuatorChannel(CobolPunctuator.values()))
      .withChannel(new UnknownCharacterChannel())
      .build();
  }

  private static class BomCharacterChannel extends Channel<Lexer> {
    @Override
    public boolean consume(CodeReader code, Lexer lexer) {
      if (code.peek() == '\ufeff') {
        code.pop();
        code.setColumnPosition(code.getColumnPosition() - 1);
        return true;
      }
      return false;
    }
  }
}
