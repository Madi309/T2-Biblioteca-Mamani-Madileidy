package com.cibertec.biblioteca.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReservaRequest {

    @NotNull(message = "Debe ingresar la cantidad de ejemplares que desea reservar")
    @Positive(message = "Debe reservar como mínimo un ejemplar")
    private Integer cantidad;

}
