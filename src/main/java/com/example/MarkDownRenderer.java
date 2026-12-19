package com.example;

import com.vladsch.flexmark.ast.BlockQuote;
import com.vladsch.flexmark.ast.BulletList;
import com.vladsch.flexmark.ast.Code;
import com.vladsch.flexmark.ast.Emphasis;
import com.vladsch.flexmark.ast.FencedCodeBlock;
import com.vladsch.flexmark.ast.HardLineBreak;
import com.vladsch.flexmark.ast.Heading;
import com.vladsch.flexmark.ast.Link;
import com.vladsch.flexmark.ast.ListItem;
import com.vladsch.flexmark.ast.OrderedList;
import com.vladsch.flexmark.ast.Paragraph;
import com.vladsch.flexmark.ast.SoftLineBreak;
import com.vladsch.flexmark.ast.StrongEmphasis;
import com.vladsch.flexmark.ast.Text;
import com.vladsch.flexmark.ast.ThematicBreak;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.ast.Node;

public class MarkDownRenderer {

    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String ITALIC = "\u001B[3m";
    private static final String CYAN = "\u001B[36m";
    private static final String BLUE = "\u001B[34m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String GRAY = "\u001B[90m";

    private final Parser parser;

    public MarkDownRenderer() {
        parser = Parser.builder().build();
    }

    public String render(String markdown) {
        Node document = parser.parse(markdown);

        StringBuilder output = new StringBuilder();

        renderChildren(document, output);

        return output.toString();
    }

    private void renderChildren(Node parent, StringBuilder out) {
        Node child = parent.getFirstChild();

        while (child != null) {
            renderNode(child, out);
            child = child.getNext();
        }
    }

    private void renderNode(Node node, StringBuilder out) {

        // Títulos
        if (node instanceof Heading heading) {
            String color = heading.getLevel() == 1
                    ? CYAN
                    : BLUE;

            out.append(BOLD).append(color);

            renderChildren(node, out);

            out.append(RESET).append("\n\n");
        } // Parágrafos
        else if (node instanceof Paragraph) {
            renderChildren(node, out);
            out.append("\n\n");
        } // Negrito
        else if (node instanceof StrongEmphasis) {
            out.append(BOLD);
            renderChildren(node, out);
            out.append(RESET);
        } // Itálico
        else if (node instanceof Emphasis) {
            out.append(ITALIC);
            renderChildren(node, out);
            out.append(RESET);
        } // Código inline
        else if (node instanceof Code code) {
            out.append(GREEN)
                    .append(code.getText())
                    .append(RESET);
        } // Blocos de código
        else if (node instanceof FencedCodeBlock code) {
            String language = code.getInfo().toString().trim();

            out.append("\n")
                    .append(GRAY)
                    .append("┌── ")
                    .append(language.isEmpty() ? "code" : language)
                    .append(" ──")
                    .append(RESET)
                    .append("\n");
                    
            String content = code.getContentChars().toString().stripTrailing();
            String highlighted = SyntaxHighlighter.highlight(content, language);

            out.append("  ").append(highlighted.replace("\n", "\n  ")).append("\n");

            out.append(GRAY)
                    .append("└────────────────")
                    .append(RESET)
                    .append("\n\n");
        } // Listas
        else if (node instanceof BulletList) {
            renderChildren(node, out);
            out.append("\n");
        } else if (node instanceof OrderedList) {
            renderChildren(node, out);
            out.append("\n");
        } else if (node instanceof ListItem) {
            out.append(GREEN).append("  • ").append(RESET);
            renderChildren(node, out);
        } // Links
        else if (node instanceof Link link) {
            out.append(CYAN);
            renderChildren(node, out);
            out.append(RESET)
                    .append(" ")
                    .append(GRAY)
                    .append("(")
                    .append(link.getUrl())
                    .append(")")
                    .append(RESET);
        } // Citações
        else if (node instanceof BlockQuote) {
            out.append(GRAY).append("  │ ").append(RESET);
            renderChildren(node, out);
        } // Texto normal
        else if (node instanceof Text text) {
            out.append(text.getChars());
        } // Quebras de linha
        else if (node instanceof SoftLineBreak
                || node instanceof HardLineBreak) {
            out.append("\n");
        } // Separador horizontal
        else if (node instanceof ThematicBreak) {
            out.append(GRAY)
                    .append("────────────────────────")
                    .append(RESET)
                    .append("\n\n");
        } // Outros nós: percorre os filhos
        else {
            renderChildren(node, out);
        }
    }
}
