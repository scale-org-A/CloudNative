package com.transportista.guias.repository;

import com.transportista.guias.entity.GuiaDespacho;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repositorio JPA para la entidad GuiaDespacho.
 */
@Repository
public interface GuiaDespachoRepository extends JpaRepository<GuiaDespacho, Long>, JpaSpecificationExecutor<GuiaDespacho> {

    List<GuiaDespacho> findByTransportistaIgnoreCaseAndFecha(String transportista, LocalDate fecha);
}
