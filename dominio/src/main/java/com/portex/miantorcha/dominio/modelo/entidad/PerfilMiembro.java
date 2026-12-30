package com.portex.miantorcha.dominio.modelo.entidad;

public enum PerfilMiembro {
    MIEMBRO("MIEMBRO"),
    DIRECTOR_GP("DIRECTOR_GP"),
    LIDER("LIDER"),
    VISITA("VISITA");

    private final String valor;

    PerfilMiembro(String valor) {
        this.valor = valor;
    }

    public String getValor() {
        return valor;
    }

    public static PerfilMiembro desdeValor(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new com.portex.compartido.dominio.excepcion.ExcepcionValorObligatorio(
                    "Se debe ingresar el perfil");
        }

        for (PerfilMiembro perfil : values()) {
            if (perfil.valor.equalsIgnoreCase(valor.trim())) {
                return perfil;
            }
        }
        throw new com.portex.compartido.dominio.excepcion.ExcepcionValorInvalido(
                "El perfil debe ser uno de: MIEMBRO, DIRECTOR_GP, LIDER, VISITA");
    }
}
