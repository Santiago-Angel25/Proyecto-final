package usco.edu.co.Proyecto.Final.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.Period;

/**
 * Agrupa y valida los datos necesarios para registrar una cuenta.
 */
public record UsuarioRegistroRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Pattern(regexp = "^[\\p{L} ]{2,80}$", message = "El nombre solo puede contener letras y espacios")
        String nombre,

        @NotBlank(message = "El apellido es obligatorio")
        @Pattern(regexp = "^[\\p{L} ]{2,80}$", message = "El apellido solo puede contener letras y espacios")
        String apellido,

        @NotNull(message = "La fecha de nacimiento es obligatoria")
        @Past(message = "La fecha de nacimiento debe estar en el pasado")
        LocalDate fechaNacimiento,

        @NotBlank(message = "El tipo de documento es obligatorio")
        @Pattern(regexp = "(?i)^(CEDULA|PASAPORTE|EXTRANJERO)$", message = "Tipo de documento invalido")
        String tipoDocumento,

        @NotBlank(message = "El numero de documento es obligatorio")
        @Pattern(regexp = "^[0-9]{6,15}$", message = "El documento debe tener entre 6 y 15 digitos")
        String numeroDocumento,

        @NotBlank(message = "El telefono es obligatorio")
        @Pattern(regexp = "^[0-9]{10}$", message = "El telefono debe tener 10 digitos")
        String telefono,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato valido")
        String correo,

        @NotBlank(message = "La contrasena es obligatoria")
        @Size(min = 8, max = 60, message = "La contraseÃ±a debe tener entre 8 y 60 caracteres")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&]).+$",
                message = "La contrasena debe tener mayuscula, minuscula, numero y caracter especial"
        )
        String password
) {
    /**
     * Comprueba que la fecha de nacimiento corresponda a una persona mayor de edad.
     */
    @AssertTrue(message = "Debes ser mayor de 18 aÃ±os")
    public boolean isMayorDeEdad() {
        return fechaNacimiento != null && Period.between(fechaNacimiento, LocalDate.now()).getYears() >= 18;
    }
}
