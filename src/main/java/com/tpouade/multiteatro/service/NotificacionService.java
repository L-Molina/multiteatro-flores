package com.tpouade.multiteatro.service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import com.tpouade.multiteatro.exception.ServicioNoDisponibleException;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

/**
 * Envia el mail de confirmacion de compra con un QR real por entrada.
 *
 * El QR contiene solamente el codigo canonico (TCK-...), igual que el que se
 * muestra en pantalla. Se adjunta como PNG y tambien se incrusta inline para
 * que se vea directamente en el cuerpo del mail.
 *
 * Si mail.enabled=false no intenta enviar: imprime el mail en el log. Asi el
 * flujo se puede demostrar sin credenciales y un fallo de SMTP nunca revierte
 * una compra ya confirmada.
 */
@Service
public class NotificacionService {

    private static final Logger log = LoggerFactory.getLogger(NotificacionService.class);
    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final int TAMANIO_QR = 320;

    private final JavaMailSender mailSender;
    private final String remitente;
    private final String bandejaContacto;
    private final boolean habilitado;

    public NotificacionService(JavaMailSender mailSender,
                               @Value("${mail.from}") String remitente,
                               @Value("${mail.contacto:}") String bandejaContacto,
                               @Value("${mail.enabled:false}") boolean habilitado) {
        this.mailSender = mailSender;
        this.remitente = remitente;
        this.bandejaContacto = bandejaContacto == null || bandejaContacto.isBlank()
                ? remitente
                : bandejaContacto.trim();
        this.habilitado = habilitado;
        log.info("Notificaciones por mail: {} (remitente: {}, contacto: {})",
                habilitado ? "habilitadas" : "deshabilitadas", remitente, this.bandejaContacto);
    }

    public void enviarConfirmacion(CompraConfirmadaEvent evento) {
        String asunto = "Confirmacion de compra #" + evento.compraId()
                + " - Multiteatro Flores";

        if (!habilitado) {
            log.info("""

                    ===== MAIL (modo consola: mail.enabled=false) =====
                    Para:      {}
                    Asunto:    {}
                    {}
                    =================================================
                    """, evento.emailDestinatario(), asunto, construirCuerpoTexto(evento));
            return;
        }

        List<QrAdjunto> qrs = generarQrs(evento);
        if (qrs.size() < evento.tickets().size()) {
            log.warn("Solo se generaron {} de {} QR para la compra {}",
                    qrs.size(), evento.tickets().size(), evento.compraId());
        }

        try {
            MimeMessage mensaje = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensaje, true, "UTF-8");
            helper.setFrom(remitente);
            helper.setTo(evento.emailDestinatario());
            helper.setSubject(asunto);
            helper.setText(construirCuerpoHtml(evento, qrs), true);

            for (QrAdjunto qr : qrs) {
                ByteArrayResource recurso = new ByteArrayResource(qr.png());
                helper.addInline(qr.cid(), recurso, "image/png");
                helper.addAttachment("entrada-" + qr.codigo() + ".png", recurso, "image/png");
            }

            mailSender.send(mensaje);
            log.info("Mail con {} QR enviado a {} (compra {})",
                    qrs.size(), evento.emailDestinatario(), evento.compraId());
        } catch (MailException | MessagingException e) {
            // La compra ya esta confirmada: un mail fallido no la debe revertir.
            log.error("No se pudo enviar el mail de la compra {} a {}: {}",
                    evento.compraId(), evento.emailDestinatario(), e.getMessage());
        }
    }

    /**
     * Envia la consulta del formulario de contacto a la bandeja del teatro
     * (Reply-To = correo del visitante) y un acuse al visitante.
     *
     * A diferencia de la confirmacion de compra, aca el mail ES el negocio:
     * si SMTP esta habilitado y falla, se propaga el error.
     *
     * @return true si salio por SMTP; false si solo se logueo (mail.enabled=false)
     */
    public boolean enviarConsultaContacto(String nombre, String email, String motivo, String mensaje) {
        String asuntoInterno = "Consulta web: " + motivo;
        String cuerpoTexto = construirConsultaTexto(nombre, email, motivo, mensaje);

        if (!habilitado) {
            log.info("""

                    ===== MAIL CONTACTO (modo consola: mail.enabled=false) =====
                    Para:      {}
                    Reply-To:  {}
                    Asunto:    {}
                    {}
                    ===========================================================
                    """, bandejaContacto, email, asuntoInterno, cuerpoTexto);
            return false;
        }

        try {
            enviarHtml(
                    bandejaContacto,
                    email,
                    asuntoInterno,
                    construirConsultaHtml(nombre, email, motivo, mensaje));
            log.info("Consulta de contacto de {} ({}) enviada a {}", nombre, email, bandejaContacto);
        } catch (MailException | MessagingException e) {
            log.error("No se pudo enviar la consulta de contacto de {}. "
                    + "Revisá MAIL_USERNAME/MAIL_PASSWORD (debe ser una contraseña "
                    + "de aplicación de Gmail de 16 caracteres).", email, e);
            throw new ServicioNoDisponibleException(
                    "No pudimos enviar tu consulta en este momento. Probá de nuevo en unos minutos o escribinos a "
                            + bandejaContacto + ".");
        }

        try {
            enviarHtml(
                    email,
                    null,
                    "Recibimos tu consulta - Multiteatro Flores",
                    construirAcuseHtml(nombre, motivo));
        } catch (MailException | MessagingException e) {
            log.warn("La consulta llegó a la bandeja pero falló el acuse a {}: {}", email, e.getMessage());
        }
        return true;
    }

    private void enviarHtml(String para, String replyTo, String asunto, String html)
            throws MessagingException {
        MimeMessage mime = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mime, false, "UTF-8");
        helper.setFrom(remitente);
        helper.setTo(para);
        if (replyTo != null && !replyTo.isBlank()) {
            helper.setReplyTo(replyTo);
        }
        helper.setSubject(asunto);
        helper.setText(html, true);
        mailSender.send(mime);
    }

    private String construirConsultaTexto(String nombre, String email, String motivo, String mensaje) {
        return """
                Nombre:  %s
                Correo:  %s
                Motivo:  %s

                %s
                """.formatted(nombre, email, motivo, mensaje);
    }

    private String construirConsultaHtml(String nombre, String email, String motivo, String mensaje) {
        return """
                <div style="font-family:Arial,Helvetica,sans-serif;color:#16342a;max-width:640px;margin:0 auto;">
                  <h2 style="margin:0 0 12px;">Nueva consulta del sitio</h2>
                  <p><strong>Nombre:</strong> %s</p>
                  <p><strong>Correo:</strong> %s</p>
                  <p><strong>Motivo:</strong> %s</p>
                  <p style="white-space:pre-wrap;border:1px solid #d7e5dc;border-radius:12px;padding:16px;">%s</p>
                  <p style="font-size:12px;color:#5b7166;">Respondé a este correo para escribirle al visitante (Reply-To).</p>
                </div>
                """.formatted(escapar(nombre), escapar(email), escapar(motivo), escapar(mensaje));
    }

    private String construirAcuseHtml(String nombre, String motivo) {
        return """
                <div style="font-family:Arial,Helvetica,sans-serif;color:#16342a;max-width:640px;margin:0 auto;">
                  <h2 style="margin:0 0 12px;">Recibimos tu consulta</h2>
                  <p>Hola <strong>%s</strong>,</p>
                  <p>Gracias por escribirnos. Tu mensaje sobre <strong>%s</strong> llegó a Multiteatro Flores
                  y te vamos a responder a este mismo correo a la brevedad.</p>
                  <p>El equipo de Multiteatro Flores</p>
                </div>
                """.formatted(escapar(nombre), escapar(motivo));
    }

    private List<QrAdjunto> generarQrs(CompraConfirmadaEvent evento) {
        List<QrAdjunto> qrs = new ArrayList<>();
        for (DatosTicket ticket : evento.tickets()) {
            if (ticket.codigo() == null || ticket.codigo().isBlank()) {
                continue;
            }
            try {
                int indice = qrs.size() + 1;
                qrs.add(new QrAdjunto(
                        "qr-entrada-" + indice + "@multiteatro",
                        ticket.entradaId(),
                        ticket.codigo(),
                        generarPng(ticket.codigo())));
            } catch (Exception e) {
                log.warn("No se pudo generar el QR de la entrada {}: {}",
                        ticket.codigo(), e.getMessage());
            }
        }
        return qrs;
    }

    private byte[] generarPng(String codigo) throws Exception {
        QRCodeWriter writer = new QRCodeWriter();
        BitMatrix matriz = writer.encode(
                codigo, BarcodeFormat.QR_CODE, TAMANIO_QR, TAMANIO_QR);
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matriz, "PNG", salida);
        return salida.toByteArray();
    }

    private String construirCuerpoTexto(CompraConfirmadaEvent evento) {
        StringBuilder sb = new StringBuilder();
        sb.append("Hola ").append(evento.nombreDestinatario()).append(",\n\n");
        sb.append("Tu compra se realizo con exito. A continuacion el detalle de tus tickets:\n\n");
        for (DatosTicket d : evento.tickets()) {
            sb.append("  - Codigo: ").append(d.codigo()).append('\n');
            sb.append("    Obra: ").append(d.obraTitulo())
              .append(d.obraClasificacion() != null ? " (" + d.obraClasificacion() + ")" : "")
              .append('\n');
            sb.append("    Funcion: ").append(d.funcionFechaHora().format(FORMATO_FECHA)).append('\n');
            sb.append("    Teatro: ").append(d.teatroNombre())
              .append(" - Sala ").append(d.salaNombre()).append('\n');
            sb.append("    Butaca: ").append(d.butacaFila()).append(d.butacaNumero()).append('\n');
            sb.append("    Precio: $").append(d.precioPagado()).append("\n\n");
        }
        sb.append("Total pagado: $").append(evento.montoTotal()).append('\n');
        sb.append("Fecha de compra: ").append(evento.fecha().format(FORMATO_FECHA)).append('\n');
        sb.append("\nEl QR de cada entrada va adjunto a este correo.\n");
        sb.append("\nGracias por tu compra.\n");
        return sb.toString();
    }

    private String construirCuerpoHtml(CompraConfirmadaEvent evento, List<QrAdjunto> qrs) {
        Map<Long, QrAdjunto> porEntrada = new HashMap<>();
        for (QrAdjunto qr : qrs) {
            porEntrada.put(qr.entradaId(), qr);
        }

        StringBuilder html = new StringBuilder();
        html.append("""
                <div style="font-family:Arial,Helvetica,sans-serif;color:#16342a;max-width:640px;margin:0 auto;">
                  <h2 style="margin:0 0 8px;">Tu compra esta confirmada</h2>
                """);
        html.append("<p>Hola <strong>").append(escapar(evento.nombreDestinatario()))
            .append("</strong>,</p>");
        html.append("<p>Estas son tus entradas. Presenta el QR de cada una en la puerta: ")
            .append("se valida una sola vez.</p>");
        html.append("<p style=\"font-size:14px;\">Total pagado: <strong>$")
            .append(evento.montoTotal())
            .append("</strong><br>Fecha de compra: ")
            .append(evento.fecha().format(FORMATO_FECHA))
            .append("</p>");

        for (DatosTicket d : evento.tickets()) {
            QrAdjunto qr = porEntrada.get(d.entradaId());
            html.append("<div style=\"border:1px solid #d7e5dc;border-radius:12px;padding:16px;margin:16px 0;text-align:center;\">");
            if (qr != null) {
                html.append("<img src=\"cid:").append(qr.cid())
                    .append("\" width=\"180\" height=\"180\" alt=\"QR de la entrada ")
                    .append(escapar(d.codigo())).append("\" style=\"display:block;margin:0 auto 12px;\">");
            }
            html.append("<p style=\"font-family:monospace;font-size:16px;font-weight:bold;margin:0 0 8px;\">")
                .append(escapar(d.codigo())).append("</p>");
            html.append("<p style=\"margin:4px 0;\"><strong>")
                .append(escapar(d.obraTitulo())).append("</strong>");
            if (d.obraClasificacion() != null) {
                html.append(" (").append(escapar(d.obraClasificacion())).append(")");
            }
            html.append("</p>");
            html.append("<p style=\"margin:4px 0;font-size:14px;\">")
                .append(d.funcionFechaHora().format(FORMATO_FECHA))
                .append("</p>");
            html.append("<p style=\"margin:4px 0;font-size:14px;\">")
                .append(escapar(d.teatroNombre())).append(" - Sala ")
                .append(escapar(d.salaNombre())).append("</p>");
            html.append("<p style=\"margin:4px 0;font-size:14px;\">Butaca ")
                .append(escapar(d.butacaFila())).append(d.butacaNumero())
                .append("</p>");
            html.append("<p style=\"margin:4px 0;font-size:14px;\">Precio: $")
                .append(d.precioPagado()).append("</p>");
            html.append("</div>");
        }

        html.append("<p style=\"font-size:12px;color:#5b7166;\">Tambien adjuntamos cada QR como imagen PNG.</p>");
        html.append("<p>Gracias por tu compra.</p></div>");
        return html.toString();
    }

    private static String escapar(String valor) {
        if (valor == null) {
            return "";
        }
        return valor
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private record QrAdjunto(String cid, Long entradaId, String codigo, byte[] png) {
    }
}
