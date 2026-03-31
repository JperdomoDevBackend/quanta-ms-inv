package com.quanta.ms.inv.application.impl;

import lombok.Getter;

@Getter
public enum ErrorInvEnum {
    ERROR_NOT_FOUND("01", "Error, El registro no fue encontrado con id"),
    ERROR_ALREADY_DELETED("02", "Error, El registro ya fue eliminado con id"),
    ERROR_NOT_FOUND_OR_DELETED("03", "Error, El registro no fue encontrado o ya fue eliminado"),
    ERROR_INVENTORY_NOT_FOUND("04", "Error, Registro de inventario no encontrado"),
    ERROR_INSUFFICIENT_STOCK("05", "Error, Stock insuficiente"),
    ERROR_NEGATIVE_QUANTITY("06", "Error, La cantidad no puede ser negativa"),
    ERROR_REQUIRED_FIELD("07", "Error, Campo requerido"),
    ERROR_ALREADY_EXISTS("08", "Error, El registro ya existe"),
    ;

    private final String message;
    private final String code;

    ErrorInvEnum(String code, String message) {
        this.code = "INV - " + code;
        this.message = message;
    }
}
