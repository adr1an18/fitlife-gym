package com.example.gym.servicio;

import java.awt.Color;
import java.io.ByteArrayOutputStream;

import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.FontFactory;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

@Service
public class CorreoServicio {

    private static final Logger log = LoggerFactory.getLogger(CorreoServicio.class);

    private final JavaMailSender mailSender;
    private final String correoGimnasio;

    public CorreoServicio(JavaMailSender mailSender,
                          @Value("${spring.mail.username}") String correoGimnasio) {
        this.mailSender = mailSender;
        this.correoGimnasio = correoGimnasio;
    }

    public boolean enviarComprobantePago(String correoDestino, String detalleCliente, double monto, String metodoPago, String fecha) {
        try {
            String destinatario = (correoDestino != null && !correoDestino.isBlank())
                    ? correoDestino.trim()
                    : correoGimnasio;

            byte[] pdfBytes = generarComprobantePdf(detalleCliente, monto, metodoPago, fecha);

            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setFrom(correoGimnasio);
            helper.setTo(destinatario);
            helper.setSubject("FitLife GYM — Comprobante de pago (S/ " + String.format("%.2f", monto) + ")");
            helper.setText(
                "¡Hola! Gracias por entrenar en FitLife GYM.\n\n" +
                "Adjuntamos tu comprobante de pago en formato PDF con el detalle de tu operación:\n" +
                "• Detalle: " + detalleCliente + "\n" +
                "• Monto pagado: S/ " + String.format("%.2f", monto) + "\n" +
                "• Método de pago: " + metodoPago + "\n" +
                "• Fecha: " + fecha + "\n\n" +
                "¡Nos vemos en el gimnasio!"
            );

            helper.addAttachment("Comprobante_Pago_FitLife.pdf", new ByteArrayResource(pdfBytes));

            mailSender.send(mimeMessage);
            return true;
        } catch (Exception e) {
            log.warn("No se pudo enviar el correo de confirmación: {}", e.getMessage());
            return false;
        }
    }

    private byte[] generarComprobantePdf(String detalleCliente, double monto, String metodoPago, String fecha) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A5, 36, 36, 36, 36);
        PdfWriter.getInstance(document, baos);
        document.open();

        Font fontTitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, new Color(185, 28, 28));
        Font fontSubtitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, Color.DARK_GRAY);
        Font fontHeaderTabla = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
        Font fontCampo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.BLACK);
        Font fontValor = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
        Font fontPie = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 9, Color.GRAY);

        Paragraph titulo = new Paragraph("FITLIFE GYM", fontTitulo);
        titulo.setAlignment(Element.ALIGN_CENTER);
        document.add(titulo);

        Paragraph subtitulo = new Paragraph("COMPROBANTE ELECTRÓNICO DE PAGO\n\n", fontSubtitulo);
        subtitulo.setAlignment(Element.ALIGN_CENTER);
        document.add(subtitulo);

        PdfPTable tabla = new PdfPTable(2);
        tabla.setWidthPercentage(100);
        tabla.setWidths(new float[]{38f, 62f});

        PdfPCell header = new PdfPCell(new Phrase("DETALLE DE LA TRANSACCIÓN", fontHeaderTabla));
        header.setColspan(2);
        header.setBackgroundColor(new Color(185, 28, 28));
        header.setPadding(8);
        header.setHorizontalAlignment(Element.ALIGN_CENTER);
        tabla.addCell(header);

        agregarFila(tabla, "Cliente / Plan:", detalleCliente, fontCampo, fontValor);
        agregarFila(tabla, "Monto Pagado:", "S/ " + String.format("%.2f", monto), fontCampo, fontValor);
        agregarFila(tabla, "Método de Pago:", metodoPago, fontCampo, fontValor);
        agregarFila(tabla, "Fecha de Emisión:", fecha, fontCampo, fontValor);
        agregarFila(tabla, "Estado:", "PAGADO / CONFIRMADO", fontCampo, fontValor);

        document.add(tabla);

        Paragraph pie = new Paragraph(
            "\nAv. Circunvalación 1757, San Luis 15022 • Tel: +51 901 343 899\n" +
            "¡Gracias por entrenar con nosotros!",
            fontPie
        );
        pie.setAlignment(Element.ALIGN_CENTER);
        document.add(pie);

        document.close();
        return baos.toByteArray();
    }

    private void agregarFila(PdfPTable tabla, String etiqueta, String valor, Font fontCampo, Font fontValor) {
        PdfPCell celdaEtiqueta = new PdfPCell(new Phrase(etiqueta, fontCampo));
        celdaEtiqueta.setPadding(7);
        celdaEtiqueta.setBackgroundColor(new Color(245, 245, 245));
        tabla.addCell(celdaEtiqueta);

        PdfPCell celdaValor = new PdfPCell(new Phrase(valor != null ? valor : "-", fontValor));
        celdaValor.setPadding(7);
        tabla.addCell(celdaValor);
    }
}