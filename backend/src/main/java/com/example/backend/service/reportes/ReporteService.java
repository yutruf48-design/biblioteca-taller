package com.example.backend.service.reportes;

import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Map;

@Service
public class ReporteService {

    // Genera una ficha HTML que se puede imprimir desde el navegador.
    public String ficha(String titulo, Map<String, Object> datos) {
        return """
                <!doctype html>
                <html lang="es">
                <head>
                    <meta charset="utf-8">
                    <title>Biblioteca</title>
                    <style>
                        body {
                            font-family: Arial, sans-serif;
                            max-width: 1000px;
                            margin: 35px auto;
                            color: #172b3a;
                        }

                        h1 {
                            border-bottom: 3px solid #17667a;
                            padding-bottom: 12px;
                        }

                        table {
                            border-collapse: collapse;
                            width: 100%;
                            margin: 12px 0;
                        }

                        th, td {
                            border: 1px solid #cbd5e1;
                            text-align: left;
                            padding: 8px;
                            vertical-align: top;
                        }

                        th {
                            background: #eef4f7;
                            width: 25%;
                        }

                        p {
                            color: #52616b;
                        }

                        @media print {
                            body {
                                margin: 0;
                                font-size: 10pt;
                            }

                            .ayuda {
                                display: none;
                            }

                            tr {
                                break-inside: avoid;
                            }
                        }
                    </style>
                </head>
                <body>
                    <h1>
                """
                + escape(titulo)
                + "</h1>"
                + "<p class='ayuda'>Para imprimir o guardar como PDF utiliza "
                + "Ctrl+P o la opción Imprimir del navegador.</p>"
                + valor(datos)
                + "</body></html>";
    }

    // Convierte registros, listas y valores simples en contenido HTML.
    private String valor(Object dato) {
        if (dato == null) {
            return "—";
        }

        if (dato instanceof Map<?, ?> mapa) {
            StringBuilder html = new StringBuilder("<table>");

            mapa.forEach((clave, contenido) ->
                    html.append("<tr><th>")
                            .append(escape(clave.toString()))
                            .append("</th><td>")
                            .append(valor(contenido))
                            .append("</td></tr>")
            );

            return html.append("</table>").toString();
        }

        if (dato instanceof Collection<?> lista) {
            StringBuilder html = new StringBuilder();

            for (Object elemento : lista) {
                html.append("<div>")
                        .append(valor(elemento))
                        .append("</div>");
            }

            return html.toString();
        }

        return escape(dato.toString());
    }

    // Evita que los datos recibidos se interpreten como etiquetas HTML.
    private String escape(String texto) {
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}