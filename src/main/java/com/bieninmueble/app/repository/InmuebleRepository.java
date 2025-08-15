package com.bieninmueble.app.repository;

import com.bieninmueble.app.model.Inmueble;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface InmuebleRepository extends JpaRepository<Inmueble, Long> {

    // Buscar por ciudad (insensible a mayúsculas/minúsculas y tildes)
    @Query("SELECT i FROM Inmueble i WHERE " +
           "UPPER(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(i.ciudad, 'á', 'a'), 'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u')) LIKE " +
           "UPPER(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(CONCAT('%', :ciudad, '%'), 'á', 'a'), 'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u'))")
    List<Inmueble> findByCiudad(@Param("ciudad") String ciudad);

    // Buscar por departamento (insensible a mayúsculas/minúsculas y tildes)
    @Query("SELECT i FROM Inmueble i WHERE " +
           "UPPER(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(i.departamento, 'á', 'a'), 'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u')) LIKE " +
           "UPPER(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(CONCAT('%', :departamento, '%'), 'á', 'a'), 'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u'))")
    List<Inmueble> findByDepartamento(@Param("departamento") String departamento);

    @Query("SELECT i FROM Inmueble i WHERE " +
           "(:ciudad IS NULL OR :ciudad = '' OR UPPER(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(i.ciudad, 'á', 'a'), 'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u')) LIKE UPPER(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(CONCAT('%', :ciudad, '%'), 'á', 'a'), 'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u'))) AND " +
           "(:departamento IS NULL OR :departamento = '' OR UPPER(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(i.departamento, 'á', 'a'), 'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u')) LIKE UPPER(REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(CONCAT('%', :departamento, '%'), 'á', 'a'), 'é', 'e'), 'í', 'i'), 'ó', 'o'), 'ú', 'u'))) AND " +
           "(:avaluoMax IS NULL OR i.avaluo <= :avaluoMax)")
    List<Inmueble> findByFiltros(@Param("ciudad") String ciudad,
                                 @Param("departamento") String departamento,
                                 @Param("avaluoMax") BigDecimal avaluoMax);
}