package com.ipn.escom.tt1.ast;

import java.util.List;
import java.util.Map;

/**
 * Genera la representación DOT (Graphviz) del árbol de sintaxis concreto
 * producido por la gramática. El diagrama se dibuja de arriba (raíz) hacia
 * abajo (hojas), con nodos elípticos blancos, borde y texto negros, y cada nodo
 * recibe un identificador único con el formato N00001, N00002, etc.
 *
 * <p>El estilo reproduce el árbol de sintaxis de referencia del proyecto: los
 * no terminales ({@code Relacion}, {@code ListaAtributos}, {@code expr_bool},
 * ...) y los terminales ({@code PROY}, {@code (}, {@code ;}, {@code TABLA.R},
 * ...) aparecen como etiquetas dentro de elipses, sin rellenos de color. El
 * detalle léxico de cada nodo (por ejemplo {@code R.a}) se conserva únicamente
 * en el tooltip para no alterar la lectura del diagrama.</p>
 */
public final class DotTreeBuilder {

    private DotTreeBuilder() {
    }

    public static String build(Map<String, Object> root) {
        StringBuilder dot = new StringBuilder();
        dot.append("digraph ArbolSintactico {\n");
        dot.append("  graph [rankdir=TB, bgcolor=\"white\", pad=\"0.3\", ")
           .append("nodesep=\"0.35\", ranksep=\"0.65\", splines=true, ")
           .append("label=\"Árbol de sintaxis\", labelloc=\"b\", ")
           .append("fontname=\"Helvetica\", fontsize=14];\n");
        dot.append("  node [shape=ellipse, style=\"filled\", fillcolor=\"white\", ")
           .append("color=\"black\", fontcolor=\"black\", fontname=\"Helvetica\", ")
           .append("fontsize=12, margin=\"0.12,0.05\", penwidth=1.2];\n");
        dot.append("  edge [color=\"black\", penwidth=1.1, arrowsize=0.8];\n");
        walk(root, dot, new int[] { 1 });
        dot.append("}\n");
        return dot.toString();
    }

    private static String walk(Map<String, Object> node, StringBuilder dot, int[] counter) {
        String id = String.format("N%05d", counter[0]++);
        String label = text(node.get("label"));
        String detail = text(node.get("detail"));

        dot.append("  ").append(id)
           .append(" [label=\"").append(escapeDot(label)).append("\"")
           .append(", tooltip=\"").append(escapeDot(label + (detail.isEmpty() ? "" : " · " + detail))).append("\"];\n");

        List<Map<String, Object>> children = children(node);
        for (Map<String, Object> child : children) {
            Object raw = child.get("node");
            if (!(raw instanceof Map<?, ?>)) {
                continue;
            }
            @SuppressWarnings("unchecked")
            Map<String, Object> childNode = (Map<String, Object>) raw;
            String childId = walk(childNode, dot, counter);
            String edge = text(child.get("edge"));
            dot.append("  ").append(id).append(" -> ").append(childId);
            if (!edge.isEmpty()) {
                dot.append(" [label=\"").append(escapeDot(edge)).append("\"]");
            }
            dot.append(";\n");
        }
        return id;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> children(Map<String, Object> node) {
        Object raw = node.get("children");
        if (raw instanceof List<?>) {
            return (List<Map<String, Object>>) raw;
        }
        return List.of();
    }

    private static String text(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private static String escapeDot(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
