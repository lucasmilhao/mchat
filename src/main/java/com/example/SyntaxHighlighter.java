package com.example;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SyntaxHighlighter {

    private static final String RESET = "\u001B[0m";
    private static final String MAGENTA = "\u001B[35m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN = "\u001B[36m";
    private static final String GRAY = "\u001B[90m";
    private static final String ORANGE = "\u001B[38;5;208m";

    private static final Set<String> KEYWORDS = Set.of(
        "abstract", "async", "await", "break", "case", "catch", "class", "const",
        "continue", "def", "default", "do", "elif", "else", "enum", "export",
        "extends", "false", "final", "finally", "fn", "for", "from", "func",
        "function", "if", "implements", "import", "in", "interface", "lambda",
        "let", "new", "nil", "null", "package", "private", "protected", "public",
        "return", "self", "static", "struct", "super", "switch", "this", "throw",
        "throws", "true", "try", "type", "var", "void", "while", "with", "yield",
        "None", "True", "False", "int", "long", "double", "float", "boolean",
        "string", "char", "bool"
    );

    private static final Set<String> HASH_COMMENT_LANGS = Set.of(
        "python", "py", "bash", "sh", "shell", "yaml", "yml", "ruby", "rb", "toml"
    );

    private static final String COMMON =
        "|(?<string>\"(?:\\\\.|[^\"\\\\\\n])*\"|'(?:\\\\.|[^'\\\\\\n])*'|`[^`]*`)"
      + "|(?<number>\\b\\d+(?:\\.\\d+)?\\b)"
      + "|(?<word>[A-Za-z_][A-Za-z0-9_]*)";

    private static final Pattern C_STYLE =
        Pattern.compile("(?<comment>//.*|/\\*[\\s\\S]*?\\*/)" + COMMON);

    private static final Pattern HASH_STYLE =
        Pattern.compile("(?<comment>#.*)" + COMMON);

    public static String highlight(String code, String language) {
        Pattern pattern = HASH_COMMENT_LANGS.contains(language.toLowerCase())
            ? HASH_STYLE
            : C_STYLE;

        Matcher m = pattern.matcher(code);
        StringBuilder out = new StringBuilder();
        int last = 0;

        while (m.find()) {
            out.append(code, last, m.start());
            String token = m.group();

            if (m.group("comment") != null) {
                out.append(GRAY).append(token).append(RESET);
            } else if (m.group("string") != null) {
                out.append(GREEN).append(token).append(RESET);
            } else if (m.group("number") != null) {
                out.append(ORANGE).append(token).append(RESET);
            } else { // word
                boolean isCall = m.end() < code.length() && code.charAt(m.end()) == '(';
                if (KEYWORDS.contains(token)) {
                    out.append(MAGENTA).append(token).append(RESET);
                } else if (isCall) {
                    out.append(YELLOW).append(token).append(RESET);
                } else if (Character.isUpperCase(token.charAt(0))) {
                    out.append(CYAN).append(token).append(RESET);
                } else {
                    out.append(token);
                }
            }
            last = m.end();
        }
        out.append(code.substring(last));
        return out.toString();
    }
}