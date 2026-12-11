package com.cesur.taller.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TipoCliente {
    EMPRESA("Empresa"),
    PARTICULAR("Particular");

    private final String valorJson;

    TipoCliente(String valorJson) {
        this.valorJson = valorJson;
    }

    @JsonValue
    public String getValorJson() {
        return valorJson;
    }

    @JsonCreator
    public static TipoCliente fromValor(String valor) {
        if (valor == null) {
            return null;
        }
        for (TipoCliente tipo : values()) {
            if (tipo.name().equalsIgnoreCase(valor) || tipo.valorJson.equalsIgnoreCase(valor)) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("Tipo de cliente no válido: " + valor);
    }
}