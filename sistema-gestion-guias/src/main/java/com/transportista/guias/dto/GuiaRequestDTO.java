package com.transportista.guias.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;

/**
 * DTO para recibir los datos de creación y actualización de una guía.
 */
@Getter
@Setter
@NoArgsConstructor
public class GuiaRequestDTO {

    @NotBlank(message = "El número de guía es obligatorio")
    private String numeroGuia;

    @NotBlank(message = "El transportista es obligatorio")
    private String transportista;

    @NotNull(message = "La fecha de la guía es obligatoria")
    private LocalDate fecha;

    @NotBlank(message = "El origen es obligatorio")
    private String origen;

    @NotBlank(message = "El destino es obligatorio")
    private String destino;

    @NotBlank(message = "El estado es obligatorio")
    private String estado;

    private String rutaArchivoS3;
}
