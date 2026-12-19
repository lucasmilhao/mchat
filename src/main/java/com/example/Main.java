
package com.example;

import java.io.PrintWriter;

import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import com.example.ui.TextBox;

public class Main {

    private static final String RESET = "\u001B[0m";
    private static final String CYAN = "\u001B[36m";

    public static void main(String[] args) throws Exception {

        String model = args.length > 0 ? args[0] : "llama3.2";

        OllamaService ollama = new OllamaService(model);

        try (Terminal terminal = TerminalBuilder.builder()
                .system(true)
                .build()) {

            PrintWriter out = terminal.writer();

            TextBox textBox = new TextBox(terminal);

            out.println(CYAN + "Ollama Chat" + RESET);
            out.println("Modelo: " + model);
            out.println("Digite /exit para sair ou /clear para limpar o histórico.");
            out.flush();

            while (true) {

                String prompt = textBox.readLine();

                if (prompt == null || prompt.strip().equals("/exit")) {
                    out.println("Até logo.\n");
                    out.flush();
                    break;
                }

                if (prompt.isBlank()) {
                    continue;
                }

                if (prompt.strip().equals("/clear-history")) {
                    ollama.clearHistory();

                    out.println("Histórico limpo.\n");
                    out.flush();
                    continue;
                }

                if (prompt.strip().equals("/clear")) {
                    clearTerminal(out);
                    continue;
                }

                out.println(CYAN + "Ollama" + RESET);
                out.flush();

                StreamingMarkdownPrinter printer =
                        new StreamingMarkdownPrinter(out);

                try {
                    printer.start();

                    ollama.chatStream(prompt, printer::accept);

                    printer.finish();
                    out.println();

                } catch (Exception e) {
                    printer.finish();

                    out.println(
                            "\u001B[31mErro: "
                            + e.getMessage()
                            + RESET
                    );
                }

                out.flush();
            }
        }
    }

    private static void clearTerminal(PrintWriter out) {
    out.print("\u001B[2J\u001B[H");
    out.flush();
}
}
