package com.giftcraft.giftcraft_api.dto;
import com.giftcraft.giftcraft_api.model.Rol;
public record UsuarioResponse(
        Integer id, String nombre, String telefono, String correo, Rol rol
) {}