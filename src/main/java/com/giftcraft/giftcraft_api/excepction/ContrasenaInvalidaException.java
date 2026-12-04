package com.giftcraft.giftcraft_api.excepction;
public class ContrasenaInvalidaException extends RuntimeException {
    public ContrasenaInvalidaException() {
        super("La contraseña debe ocupar como máximo 72 bytes en UTF-8.");
    }
}