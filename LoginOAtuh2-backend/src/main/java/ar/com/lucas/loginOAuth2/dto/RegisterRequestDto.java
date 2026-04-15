package ar.com.lucas.loginOAuth2.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size; 

public record RegisterRequestDto(
    @NotBlank(message = "El nombre es obligatorio")
    String firstName,
    
    @NotBlank(message = "El apellido es obligatorio")
    String lastName,
    
    @NotNull(message = "La fecha de nacimiento es obligatoria")
    @Past(message = "La fecha debe ser en el pasado")
    LocalDate birthDate,
    
    @NotBlank(message = "El username es obligatorio")
    String username,
    
    @Email(message = "El formato del email no es válido")
    @NotBlank(message = "El email es obligatorio")
    String email,
    
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
    String password
) {}