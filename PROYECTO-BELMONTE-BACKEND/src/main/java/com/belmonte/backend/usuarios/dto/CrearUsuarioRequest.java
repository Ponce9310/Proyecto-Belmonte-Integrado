package com.belmonte.backend.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Lo usa el administrador para crear usuarios con cualquier rol. */
public record CrearUsuarioRequest(
        @NotBlank String nombre,
        String apellido,
        @NotBlank @Email String correo,
        @NotBlank @Size(min = 8) String password,
        @NotBlank String rol
) {}
