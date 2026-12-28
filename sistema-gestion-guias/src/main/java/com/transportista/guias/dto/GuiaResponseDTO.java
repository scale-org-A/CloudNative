package com.transportista.guias.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO de respuesta que devuelve información de una guía de despacho.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GuiaResponseDTO {

    private Long id;
    private String numeroGuia;
    private String transportista;
    private LocalDate fecha;
    private String origen;
    private String destino;
    private String estado;
    private String rutaArchivoS3;
    private LocalDateTime fechaCreacion;
}
