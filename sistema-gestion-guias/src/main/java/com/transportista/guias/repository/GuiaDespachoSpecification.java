package com.transportista.guias.repository;

import com.transportista.guias.entity.GuiaDespacho;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.Locale;

public final class GuiaDespachoSpecification {

    private GuiaDespachoSpecification() {
    }

    public static Specification<GuiaDespacho> tieneArchivoEnS3() {
        return (root, query, criteriaBuilder) -> criteriaBuilder.isNotNull(root.get("rutaArchivoS3"));
    }

    public static Specification<GuiaDespacho> transportistaIgual(String transportista) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        criteriaBuilder.lower(root.get("transportista")),
                        transportista.toLowerCase(Locale.ROOT)
                );
    }

    public static Specification<GuiaDespacho> fechaMayorOIgual(LocalDate fechaDesde) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.greaterThanOrEqualTo(root.get("fecha"), fechaDesde);
    }

    public static Specification<GuiaDespacho> fechaMenorOIgual(LocalDate fechaHasta) {
        return (root, query, criteriaBuilder) -> criteriaBuilder.lessThanOrEqualTo(root.get("fecha"), fechaHasta);
    }

    public static Specification<GuiaDespacho> estadoIgual(String estado) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(
                        criteriaBuilder.lower(root.get("estado")),
                        estado.toLowerCase(Locale.ROOT)
                );
    }
}
