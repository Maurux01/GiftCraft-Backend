

package com.giftcraft.giftcraft_api.excepction;
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}