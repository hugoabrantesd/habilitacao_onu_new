package br.com.hugo.habilitacao_onu_new.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum Office {

    ADMIN("ADMIN"),
    SUPERVISOR("SUPERVISOR"),
    PARCEIRO("PARCEIRO"),
    SERVICE_DESK("SERVICE_DESK"),
    TECNICO_MATRIZ("TECNICO_MATRIZ"),
    TECNICO("TECNICO");

    private final String value;

    Office(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return this.value;
    }

}
