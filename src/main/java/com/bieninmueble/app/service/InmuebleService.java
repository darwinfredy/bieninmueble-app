package com.bieninmueble.app.service;

import com.bieninmueble.app.model.Inmueble;
import com.bieninmueble.app.repository.InmuebleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
public class InmuebleService {

    @Autowired
    private InmuebleRepository inmuebleRepository;

    // Porcentaje por defecto para calcular oferta mínima (70% del avalúo)
    private static final BigDecimal PORCENTAJE_OFERTA_MINIMA = new BigDecimal("0.70");

    /**
     * Calcula la oferta mínima basada en el avalúo
     * @param avaluo El avalúo del inmueble
     * @return La oferta mínima calculada (70% del avalúo por defecto)
     */
    public BigDecimal calcularOfertaMinima(BigDecimal avaluo) {
        if (avaluo == null || avaluo.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return avaluo.multiply(PORCENTAJE_OFERTA_MINIMA).setScale(0, RoundingMode.HALF_UP);
    }

    /**
     * Calcula la oferta mínima basada en el avalúo con porcentaje personalizado
     * @param avaluo El avalúo del inmueble
     * @param porcentaje El porcentaje a aplicar (entre 0.01 y 1.00)
     * @return La oferta mínima calculada
     */
    public BigDecimal calcularOfertaMinima(BigDecimal avaluo, BigDecimal porcentaje) {
        if (avaluo == null || avaluo.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        if (porcentaje == null || porcentaje.compareTo(BigDecimal.ZERO) <= 0 || 
            porcentaje.compareTo(BigDecimal.ONE) > 0) {
            porcentaje = PORCENTAJE_OFERTA_MINIMA;
        }
        return avaluo.multiply(porcentaje).setScale(0, RoundingMode.HALF_UP);
    }

    @Transactional(readOnly = true)
    public List<Inmueble> obtenerTodos() {
        return inmuebleRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Inmueble> obtenerTodosPaginado(Pageable pageable) {
        return inmuebleRepository.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Inmueble> obtenerPorId(Long id) {
        return inmuebleRepository.findById(id);
    }

    @Transactional
    public Inmueble guardar(Inmueble inmueble) {
        // Calcular oferta mínima si no está establecida o es menor al mínimo recomendado
        if (inmueble.getAvaluo() != null) {
            BigDecimal ofertaMinimaSugerida = calcularOfertaMinima(inmueble.getAvaluo());
            if (inmueble.getOfertaminima() == null || 
                inmueble.getOfertaminima().compareTo(ofertaMinimaSugerida) < 0) {
                inmueble.setOfertaminima(ofertaMinimaSugerida);
            }
        }
        return inmuebleRepository.save(inmueble);
    }

    @Transactional
    public Inmueble actualizar(Long id, Inmueble datosNuevos) {
        return obtenerPorId(id).map(inmuebleExistente -> {
            inmuebleExistente.setDescripcion(datosNuevos.getDescripcion());
            inmuebleExistente.setFechadecitacion(datosNuevos.getFechadecitacion());
            inmuebleExistente.setCiudad(datosNuevos.getCiudad());
            inmuebleExistente.setDepartamento(datosNuevos.getDepartamento());
            inmuebleExistente.setBieninmueble(datosNuevos.getBieninmueble());
            inmuebleExistente.setAvaluo(datosNuevos.getAvaluo());
            
            // Calcular oferta mínima si el avalúo cambió
            if (datosNuevos.getAvaluo() != null) {
                BigDecimal ofertaMinimaSugerida = calcularOfertaMinima(datosNuevos.getAvaluo());
                if (datosNuevos.getOfertaminima() == null || 
                    datosNuevos.getOfertaminima().compareTo(ofertaMinimaSugerida) < 0) {
                    inmuebleExistente.setOfertaminima(ofertaMinimaSugerida);
                } else {
                    inmuebleExistente.setOfertaminima(datosNuevos.getOfertaminima());
                }
            } else {
                inmuebleExistente.setOfertaminima(datosNuevos.getOfertaminima());
            }
            
            inmuebleExistente.setBienmueble(datosNuevos.isBienmueble());
            return inmuebleRepository.save(inmuebleExistente);
        }).orElse(null);
    }

    @Transactional
    public boolean eliminar(Long id) {
        if (inmuebleRepository.existsById(id)) {
            inmuebleRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Transactional(readOnly = true)
    public List<Inmueble> buscarConFiltros(String ciudad, String departamento, BigDecimal avaluoMax) {
        return inmuebleRepository.findByFiltros(ciudad, departamento, avaluoMax);
    }
}