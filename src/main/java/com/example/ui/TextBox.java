
package com.example.ui;

import java.io.IOException;

import org.jline.terminal.Attributes;
import org.jline.terminal.Terminal;

public class TextBox {

    private static final String RESET = "\u001B[0m";
    private static final String CYAN = "\u001B[36m";
    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";

    private final Terminal terminal;

    public TextBox(Terminal terminal) {
        this.terminal = terminal;
    }

    public String readLine() throws IOException {
        Attributes originalAttributes = terminal.enterRawMode();

        try {
            return readInput();
        } finally {
            // Restaura o terminal mesmo se ocorrer algum erro.
            terminal.setAttributes(originalAttributes);
        }
    }

    private String readInput() throws IOException {
        var reader = terminal.reader();
        var out = terminal.writer();

        int width = Math.max(terminal.getWidth(), 20);
        int inputWidth = width - 4;

        StringBuilder buffer = new StringBuilder();
        int cursor = 0;

        drawBox(out, width);

        while (true) {
            redraw(out, buffer, cursor, inputWidth);

            int key = reader.read();

            if (key == -1) {
                closeBox(out);
                return null;
            }

            // Enter: envia a mensagem.
            if (key == '\r' || key == '\n') {
                closeBox(out);
                return buffer.toString();
            }

            // Ctrl+C: cancela a mensagem atual.
            if (key == 3) {
                closeBox(out);
                return "";
            }

            // Ctrl+D: sai se o campo estiver vazio.
            if (key == 4) {
                if (buffer.isEmpty()) {
                    closeBox(out);
                    return null;
                }

                if (cursor < buffer.length()) {
                    int next = buffer.offsetByCodePoints(cursor, 1);
                    buffer.delete(cursor, next);
                }

                continue;
            }

            // Backspace.
            if (key == 8 || key == 127) {
                if (cursor > 0) {
                    int previous = buffer.offsetByCodePoints(cursor, -1);
                    buffer.delete(previous, cursor);
                    cursor = previous;
                }

                continue;
            }

            // Teclas especiais: setas, Home, End e Delete.
            if (key == 27) {
                int[] sequence = readEscapeSequence(reader);

                if (sequence.length == 0) {
                    continue;
                }

                int code = sequence[sequence.length - 1];

                switch (code) {
                    case 'D' -> {
                        if (cursor > 0) {
                            cursor = buffer.offsetByCodePoints(cursor, -1);
                        }
                    }

                    case 'C' -> {
                        if (cursor < buffer.length()) {
                            cursor = buffer.offsetByCodePoints(cursor, 1);
                        }
                    }

                    case 'H' -> cursor = 0;

                    case 'F' -> cursor = buffer.length();

                    case '~' -> {
                        // Delete: ESC [ 3 ~
                        if (sequence.length >= 2
                                && sequence[sequence.length - 2] == '3'
                                && cursor < buffer.length()) {

                            int next = buffer.offsetByCodePoints(cursor, 1);
                            buffer.delete(cursor, next);
                        }
                    }
                }

                continue;
            }

            // Ctrl+A: início da linha.
            if (key == 1) {
                cursor = 0;
                continue;
            }

            // Ctrl+E: final da linha.
            if (key == 5) {
                cursor = buffer.length();
                continue;
            }

            // Ignora outros caracteres de controle.
            if (Character.isISOControl(key)) {
                continue;
            }

            // Insere o caractere na posição atual do cursor.
            String character = new String(Character.toChars(key));
            buffer.insert(cursor, character);
            cursor += character.length();
        }
    }

    private void drawBox(java.io.PrintWriter out, int width) {
        String horizontal = "─".repeat(width - 2);

        out.print("\r\n");
        out.print(CYAN + "╭" + horizontal + "╮" + RESET + "\r\n");
        out.print(CYAN + "│" + RESET + " "
                + " ".repeat(width - 4)
                + " " + CYAN + "│" + RESET + "\r\n");
        out.print(CYAN + "╰" + horizontal + "╯" + RESET);

        // Volta para a linha interna da caixa.
        out.print("\u001B[1A\r\u001B[2C");
        out.flush();
    }

    private void redraw(
            java.io.PrintWriter out,
            StringBuilder buffer,
            int cursor,
            int inputWidth
    ) {
        int cursorPosition = buffer.codePointCount(0, cursor);

        // Calcula qual parte do texto deve ficar visível.
        int startPosition = Math.max(0, cursorPosition - inputWidth + 1);
        int endPosition = Math.min(
                buffer.codePointCount(0, buffer.length()),
                startPosition + inputWidth
        );

        int startIndex = buffer.offsetByCodePoints(0, startPosition);
        int endIndex = buffer.offsetByCodePoints(0, endPosition);

        String visibleText = buffer.substring(startIndex, endIndex);

        int visibleLength = endPosition - startPosition;
        int padding = inputWidth - visibleLength;

        int cursorColumn = cursorPosition - startPosition;

        out.print("\r\u001B[2K");

        out.print(CYAN + "│" + RESET + " ");
        if(visibleText.equalsIgnoreCase("/clear") || visibleText.equalsIgnoreCase("/clear-history")) out.print(GREEN + visibleText + RESET);
        else if(visibleText.equalsIgnoreCase("/exit") ) out.print(RED + visibleText + RESET);
        else out.print(visibleText + RESET);
        out.print(" ".repeat(Math.max(0, padding)));
        out.print(" " + CYAN + "│" + RESET);

        // Retorna o cursor para sua posição lógica.
        out.print("\r\u001B[2C");

        if (cursorColumn > 0) {
            out.print("\u001B[" + cursorColumn + "C");
        }

        out.flush();
    }

    private int[] readEscapeSequence(
            org.jline.utils.NonBlockingReader reader
    ) throws IOException {

        int first = reader.read();

        if (first != '[') {
            return new int[0];
        }

        java.util.ArrayList<Integer> sequence = new java.util.ArrayList<>();

        while (true) {
            int next = reader.read();

            if (next == -1) {
                break;
            }

            sequence.add(next);

            // Letras encerram sequências como A, B, C, D, H e F.
            if ((next >= 'A' && next <= 'Z')
                    || (next >= 'a' && next <= 'z')
                    || next == '~') {
                break;
            }
        }

        return sequence.stream().mapToInt(Integer::intValue).toArray();
    }

    private void closeBox(java.io.PrintWriter out) {
        // Vai até a linha da borda inferior e depois para a próxima linha.
        out.print("\u001B[1B\r\n");
        out.flush();
    }
}
