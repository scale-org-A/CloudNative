package com.transportista.guias.service.impl;

import com.transportista.guias.dto.GuiaRequestDTO;
import com.transportista.guias.dto.GuiaResponseDTO;
import com.transportista.guias.entity.GuiaDespacho;
import com.transportista.guias.exception.RecursoNoEncontradoException;
import com.transportista.guias.repository.GuiaDespachoRepository;
import com.transportista.guias.repository.GuiaDespachoSpecification;
import com.transportista.guias.service.GuiaDespachoService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class GuiaDespachoServiceImpl implements GuiaDespachoService {

    private final GuiaDespachoRepository guiaDespachoRepository;

    public GuiaDespachoServiceImpl(GuiaDespachoRepository guiaDespachoRepository) {
        this.guiaDespachoRepository = guiaDespachoRepository;
    }

    @Override
    public GuiaResponseDTO crearGuia(GuiaRequestDTO request) {
        GuiaDespacho guia = mapToEntity(request);
        GuiaDespacho guardada = guiaDespachoRepository.save(guia);
        return mapToResponse(guardada);
    }

    @Override
    public List<GuiaResponseDTO> obtenerGuias() {
        return guiaDespachoRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public GuiaResponseDTO obtenerGuiaPorId(Long id) {
        GuiaDespacho guia = guiaDespachoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Guía no encontrada con id: " + id));
        return mapToResponse(guia);
    }

    @Override
    public GuiaResponseDTO actualizarGuia(Long id, GuiaRequestDTO request) {
        GuiaDespacho guiaExistente = guiaDespachoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Guía no encontrada con id: " + id));

        guiaExistente.setNumeroGuia(request.getNumeroGuia());
        guiaExistente.setTransportista(request.getTransportista());
        guiaExistente.setFecha(request.getFecha());
        guiaExistente.setOrigen(request.getOrigen());
        guiaExistente.setDestino(request.getDestino());
        guiaExistente.setEstado(request.getEstado());
        guiaExistente.setRutaArchivoS3(request.getRutaArchivoS3());

        GuiaDespacho actualizada = guiaDespachoRepository.save(guiaExistente);
        return mapToResponse(actualizada);
    }

    @Override
    public GuiaResponseDTO actualizarRutaArchivoS3(Long id, String rutaArchivoS3) {
        GuiaDespacho guiaExistente = guiaDespachoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Guía no encontrada con id: " + id));

        guiaExistente.setRutaArchivoS3(rutaArchivoS3);
        GuiaDespacho actualizada = guiaDespachoRepository.save(guiaExistente);
        return mapToResponse(actualizada);
    }

    @Override
    public void eliminarGuia(Long id) {
        if (!guiaDespachoRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("Guía no encontrada con id: " + id);
        }
        guiaDespachoRepository.deleteById(id);
    }

    @Override
    public List<GuiaResponseDTO> buscarGuias(String transportista, LocalDate fecha) {
        return guiaDespachoRepository.findByTransportistaIgnoreCaseAndFecha(transportista, fecha)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<GuiaResponseDTO> obtenerHistorialArchivos(String transportista, LocalDate fechaDesde, LocalDate fechaHasta, String estado) {
        Specification<com.transportista.guias.entity.GuiaDespacho> specification = Specification.where(GuiaDespachoSpecification.tieneArchivoEnS3());

        if (transportista != null && !transportista.isBlank()) {
            specification = specification.and(GuiaDespachoSpecification.transportistaIgual(transportista));
        }
        if (fechaDesde != null) {
            specification = specification.and(GuiaDespachoSpecification.fechaMayorOIgual(fechaDesde));
        }
        if (fechaHasta != null) {
            specification = specification.and(GuiaDespachoSpecification.fechaMenorOIgual(fechaHasta));
        }
        if (estado != null && !estado.isBlank()) {
            specification = specification.and(GuiaDespachoSpecification.estadoIgual(estado));
        }

        return guiaDespachoRepository.findAll(specification)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private GuiaDespacho mapToEntity(GuiaRequestDTO request) {
        return GuiaDespacho.builder()
                .numeroGuia(request.getNumeroGuia())
                .transportista(request.getTransportista())
                .fecha(request.getFecha())
                .origen(request.getOrigen())
                .destino(request.getDestino())
                .estado(request.getEstado())
                .rutaArchivoS3(request.getRutaArchivoS3())
                .build();
    }

    private GuiaResponseDTO mapToResponse(GuiaDespacho guia) {
        return new GuiaResponseDTO(
                guia.getId(),
                guia.getNumeroGuia(),
                guia.getTransportista(),
                guia.getFecha(),
                guia.getOrigen(),
                guia.getDestino(),
                guia.getEstado(),
                guia.getRutaArchivoS3(),
                guia.getFechaCreacion()
        );
    }
}
