package com.accenture.ecommerce.models.entities.ventas;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class GeneradorDeFacturas {
    public void generarFactura(Venta venta, String path) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        String jsonPayload = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(venta);
        JsonNode rootNode = objectMapper.readTree(jsonPayload);

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                contentStream.setFont(PDType1Font.HELVETICA, 12);
                contentStream.beginText();
                contentStream.setLeading(14.5f);
                contentStream.newLineAtOffset(50, 750);

                contentStream.showText("Factura");
                contentStream.newLine();
                contentStream.newLine();

                String fechaTextoRaw = rootNode.get("fechaGeneracion").toPrettyString();

                String fechaTexto;
                if (fechaTextoRaw.startsWith("[") && fechaTextoRaw.endsWith("]")) {
                    // Eliminar corchetes y espacios
                    fechaTextoRaw = fechaTextoRaw.substring(1, fechaTextoRaw.length() - 1).trim();
                    // Dividir en partes (año, mes, día)
                    String[] partes = fechaTextoRaw.split(",");
                    if (partes.length == 3) {
                        String dia = partes[2].trim();
                        String mes = partes[1].trim();
                        String anio = partes[0].trim();
                        // Construir el formato deseado
                        fechaTexto = dia + "/" + mes + "/" + anio;
                    } else {
                        fechaTexto = "Fecha inválida";
                    }
                } else {
                    fechaTexto = "Fecha no disponible";
                }

                // Mostrar la fecha en el PDF
                contentStream.showText("Fecha: " + fechaTexto);
                contentStream.newLine();

                contentStream.newLine();
                contentStream.newLine();
                // Manejo para "vendedor"
                JsonNode vendedorNode = rootNode.get("vendedor");
                String vendedorNombre = (vendedorNode != null && vendedorNode.has("nombre"))
                        ? vendedorNode.get("nombre").asText()
                        : " ";
                contentStream.showText("Vendedor: " + vendedorNombre);
                contentStream.newLine();

                // Manejo para "cliente"
                JsonNode clienteNode = rootNode.get("cliente");
                String clienteNombre = (clienteNode != null && clienteNode.has("nombre"))
                        ? clienteNode.get("nombre").asText()
                        : "Cliente desconocido";
                contentStream.showText("Cliente: " + clienteNombre);
                contentStream.newLine();
                contentStream.newLine();
                contentStream.showText("Detalle de productos:");
                contentStream.newLine();

                JsonNode items = rootNode.get("productos");
                for (JsonNode item : items) {
                    String itemText = String.format("- %s x%d: $%.2f",
                            item.get("producto").get("nombre").asText(),
                            item.get("cantidad").asInt(),
                            item.get("precioUnitario").asDouble());
                    contentStream.showText(itemText);
                    contentStream.newLine();
                }

            contentStream.endText();
        } catch (Exception e) {
                throw new RuntimeException(e);
            }

        document.save(path);
        System.out.println("PDF generado exitosamente: " + path);
    }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
}
