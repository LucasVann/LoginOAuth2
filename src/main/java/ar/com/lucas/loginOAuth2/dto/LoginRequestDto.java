package ar.com.lucas.loginOAuth2.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequestDto(
    @NotBlank(message = "El email no puede estar vacío")
    @Email(message = "Debe ser un formato de email válido")
    String email,

    @NotBlank(message = "La contraseña es obligatoria")
    String password
) {}
