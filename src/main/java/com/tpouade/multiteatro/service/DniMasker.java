package com.tpouade.multiteatro.service;

/** Enmascarado centralizado del DNI del titular de una compra. */
public final class DniMasker {

    private DniMasker() {
    }

    /**
     * Conserva solo los últimos cuatro dígitos. Si el DNI es muy corto o no
     * tiene dígitos, se oculta completo.
     */
    public static String enmascarar(String dni) {
        if (dni == null || dni.isBlank()) {
            return dni;
        }
        String digitos = dni.replaceAll("\\D", "");
        if (digitos.length() <= 4) {
            return "****";
        }
        return "*".repeat(digitos.length() - 4) + digitos.substring(digitos.length() - 4);
    }
}
