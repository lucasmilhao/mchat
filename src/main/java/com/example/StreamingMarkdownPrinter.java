package com.example;

import java.io.PrintWriter;

public class StreamingMarkdownPrinter {

    private static final String GRAY = "\u001B[90m";
    private static final String RESET = "\u001B[0m";

    private final MarkDownRenderer renderer = new MarkDownRenderer();
    private final PrintWriter out;

    private final StringBuilder lineBuffer = new StringBuilder(); // linha ainda incompleta
    private final StringBuilder block = new StringBuilder();      // bloco em construção

    private boolean inFence = false;
    private char fenceChar;
    private int fenceLength;
    private boolean thinkingShown = false;

    public StreamingMarkdownPrinter(PrintWriter out) {
        this.out = out;
    }

    /** Mostra um indicador até o primeiro bloco ficar pronto. */
    public void start() {
        out.print(GRAY + "Pensando..." + RESET);
        out.flush();
        thinkingShown = true;
    }

    /** Chamado a cada token vindo do modelo. */
    public void accept(String token) {
        lineBuffer.append(token);

        int nl;
        while ((nl = lineBuffer.indexOf("\n")) >= 0) {
            String line = lineBuffer.substring(0, nl);
            lineBuffer.delete(0, nl + 1);
            processLine(line);
        }
    }

    /** Chamado quando o stream termina: renderiza o que sobrou. */
    public void finish() {
        if (lineBuffer.length() > 0) {
            processLine(lineBuffer.toString());
            lineBuffer.setLength(0);
        }
        flushBlock();
        clearThinking();
        inFence = false;
    }

    private void processLine(String line) {
        String trimmed = line.strip();

        // Dentro de um bloco de código: acumula tudo (inclusive linhas em branco)
        if (inFence) {
            block.append(line).append('\n');
            if (isFenceClose(trimmed)) {
                inFence = false;
                flushBlock();
            }
            return;
        }

        // Abertura de bloco de código
        if (trimmed.startsWith("```") || trimmed.startsWith("~~~")) {
            flushBlock();
            inFence = true;
            fenceChar = trimmed.charAt(0);
            fenceLength = countLeading(trimmed, fenceChar);
            block.append(line).append('\n');
            return;
        }

        // Linha em branco fecha o bloco atual (parágrafo, lista, citação)
        if (trimmed.isEmpty()) {
            flushBlock();
            return;
        }

        // Heading e separador ocupam uma linha só: renderiza na hora
        if (trimmed.matches("#{1,6}\\s+.*")
                || (block.length() == 0 && trimmed.matches("-{3,}|\\*{3,}|_{3,}"))) {
            flushBlock();
            block.append(line).append('\n');
            flushBlock();
            return;
        }

        block.append(line).append('\n');
    }

    private boolean isFenceClose(String trimmed) {
        return trimmed.length() >= fenceLength
                && trimmed.chars().allMatch(c -> c == fenceChar);
    }

    private int countLeading(String s, char c) {
        int n = 0;
        while (n < s.length() && s.charAt(n) == c) n++;
        return n;
    }

    private void flushBlock() {
        if (block.length() == 0) return;

        clearThinking();
        out.print(renderer.render(block.toString()));
        out.flush();
        block.setLength(0);
    }

    private void clearThinking() {
        if (thinkingShown) {
            out.print("\r\u001B[2K"); // volta ao início da linha e apaga
            out.flush();
            thinkingShown = false;
        }
    }
}