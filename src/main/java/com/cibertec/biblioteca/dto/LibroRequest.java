package com.cibertec.biblioteca.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LibroRequest {

    @NotBlank(message = "Debe ingresar el título del libro")
    @Size(max = 150, message = "El título debe contener como máximo 150 caracteres")
    private String titulo;

    @NotBlank(message = "Debe ingresar el nombre del autor")
    @Size(max = 100, message = "El nombre del autor debe contener como máximo 100 caracteres")
    private String autor;

    @NotBlank(message = "Debe ingresar el código ISBN del libro")
    @Pattern(
            regexp = "^[0-9]{13}$",
            message = "El código ISBN debe estar compuesto por 13 dígitos numéricos"
    )
    private String isbn;

    @NotNull(message = "Debe ingresar la cantidad de ejemplares disponibles")
    @PositiveOrZero(message = "La cantidad de ejemplares no puede ser negativa")
    private Integer stock;

}
