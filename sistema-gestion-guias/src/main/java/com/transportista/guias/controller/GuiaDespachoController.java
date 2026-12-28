package com.transportista.guias.controller;

import com.transportista.guias.dto.GuiaRequestDTO;
import com.transportista.guias.dto.GuiaResponseDTO;
import com.transportista.guias.exception.RecursoNoEncontradoException;
import com.transportista.guias.service.GuiaDespachoService;
import com.transportista.guias.service.S3Service;
import jakarta.validation.Valid;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/guias")
public class GuiaDespachoController {

    private final GuiaDespachoService guiaDespachoService;
    private final S3Service s3Service;

    public GuiaDespachoController(GuiaDespachoService guiaDespachoService, S3Service s3Service) {
        this.guiaDespachoService = guiaDespachoService;
        this.s3Service = s3Service;
    }

    @PostMapping
    public ResponseEntity<GuiaResponseDTO> crearGuia(@Valid @RequestBody GuiaRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(guiaDespachoService.crearGuia(request));
    }

    @GetMapping
    public ResponseEntity<List<GuiaResponseDTO>> obtenerGuias() {
        return ResponseEntity.ok(guiaDespachoService.obtenerGuias());
    }

    @GetMapping("/{id}")
    public ResponseEntity<GuiaResponseDTO> obtenerGuiaPorId(@PathVariable Long id) {
        return ResponseEntity.ok(guiaDespachoService.obtenerGuiaPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GuiaResponseDTO> actualizarGuia(
            @PathVariable Long id,
            @Valid @RequestBody GuiaRequestDTO request) {

        return ResponseEntity.ok(guiaDespachoService.actualizarGuia(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarGuia(@PathVariable Long id) {
        guiaDespachoService.eliminarGuia(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/subir-s3")
    public ResponseEntity<Map<String, String>> subirArchivoAS3(@PathVariable Long id) {

        GuiaResponseDTO guia = guiaDespachoService.obtenerGuiaPorId(id);
        File archivoTemporal = generarPdfTemporal(guia);

        try {
            String key = s3Service.subirArchivo(archivoTemporal, guia.getTransportista());
            guiaDespachoService.actualizarRutaArchivoS3(id, key);

            Map<String, String> respuesta = new HashMap<>();
            respuesta.put("key", key);
            respuesta.put("url", s3Service.generarS3Uri(key));

            return ResponseEntity.ok(respuesta);

        } finally {
            if (archivoTemporal.exists()) {
                archivoTemporal.delete();
            }
        }
    }

    @GetMapping("/{id}/descargar")
    public ResponseEntity<byte[]> descargarArchivo(@PathVariable Long id) {

        GuiaResponseDTO guia = guiaDespachoService.obtenerGuiaPorId(id);
        String key = guia.getRutaArchivoS3();

        if (key == null || key.isBlank()) {
            throw new RecursoNoEncontradoException("La guía no tiene archivo en S3");
        }

        byte[] contenido = s3Service.descargarArchivo(key);
        String nombreArchivo = key.substring(key.lastIndexOf("/") + 1);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombreArchivo + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(contenido);
    }

    @GetMapping("/historial")
    public ResponseEntity<List<GuiaResponseDTO>> historialArchivos(
            @RequestParam(required = false) String transportista,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaHasta,
            @RequestParam(required = false) String estado) {

        return ResponseEntity.ok(
                guiaDespachoService.obtenerHistorialArchivos(
                        transportista, fechaDesde, fechaHasta, estado
                )
        );
    }

    @GetMapping("/buscar")
    public ResponseEntity<List<GuiaResponseDTO>> buscarGuias(
            @RequestParam String transportista,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {

        return ResponseEntity.ok(
                guiaDespachoService.buscarGuias(transportista, fecha)
        );
    }

    /**
     * GENERACIÓN PDF (FIX PDFBox 2.0.30)
     */
    private File generarPdfTemporal(GuiaResponseDTO guia) {
        try {
            File archivo = File.createTempFile("guia-" + guia.getId() + "-", ".pdf");

            try (PDDocument document = new PDDocument()) {

                PDPage page = new PDPage();
                document.addPage(page);

                try (PDPageContentStream content = new PDPageContentStream(document, page)) {

                    content.beginText();
                    content.setFont(PDType1Font.HELVETICA_BOLD, 14);
                    content.newLineAtOffset(40, 750);
                    content.showText("Guía de Despacho");

                    content.newLineAtOffset(0, -20);
                    content.setFont(PDType1Font.HELVETICA, 12);

                    content.showText("Número: " + guia.getNumeroGuia());
                    content.newLineAtOffset(0, -15);
                    content.showText("Transportista: " + guia.getTransportista());
                    content.newLineAtOffset(0, -15);
                    content.showText("Fecha: " + guia.getFecha());
                    content.newLineAtOffset(0, -15);
                    content.showText("Origen: " + guia.getOrigen());
                    content.newLineAtOffset(0, -15);
                    content.showText("Destino: " + guia.getDestino());
                    content.newLineAtOffset(0, -15);
                    content.showText("Estado: " + guia.getEstado());

                    content.endText();
                }

                document.save(archivo);
            }

            return archivo;

        } catch (IOException ex) {
            throw new RuntimeException("Error al generar PDF temporal", ex);
        }
    }
}