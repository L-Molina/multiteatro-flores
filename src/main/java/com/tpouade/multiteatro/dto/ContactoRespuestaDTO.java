package com.tpouade.multiteatro.dto;

/**
 * Resultado de una consulta de contacto.
 *
 * {@code enviadaPorMail} es true solo si SMTP está habilitado y el correo
 * salió. Con {@code mail.enabled=false} la consulta se acepta igual y queda
 * impresa en el log (mismo criterio que el mail de compra).
 */
public record ContactoRespuestaDTO(String mensaje, boolean enviadaPorMail) {
}
