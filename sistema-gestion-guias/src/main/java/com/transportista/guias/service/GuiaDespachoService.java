package com.transportista.guias.service;

import com.transportista.guias.dto.GuiaRequestDTO;
import com.transportista.guias.dto.GuiaResponseDTO;

import java.time.LocalDate;
import java.util.List;

public interface GuiaDespachoService {

    GuiaResponseDTO crearGuia(GuiaRequestDTO request);

    List<GuiaResponseDTO> obtenerGuias();

    GuiaResponseDTO obtenerGuiaPorId(Long id);

    GuiaResponseDTO actualizarGuia(Long id, GuiaRequestDTO request);

    GuiaResponseDTO actualizarRutaArchivoS3(Long id, String rutaArchivoS3);

    void eliminarGuia(Long id);

    List<GuiaResponseDTO> buscarGuias(String transportista, LocalDate fecha);

    List<GuiaResponseDTO> obtenerHistorialArchivos(String transportista,
                                                 LocalDate fechaDesde,
                                                 LocalDate fechaHasta,
                                                 String estado);
}
