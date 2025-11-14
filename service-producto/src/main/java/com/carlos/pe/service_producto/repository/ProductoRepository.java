package com.carlos.pe.service_producto.repository;

import com.carlos.pe.service_producto.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    @Query("SELECT p FROM Producto p WHERE " +
            "LOWER(p.nombre) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.descripcion) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Producto> searchByKeyword(@Param("keyword") String keyword);
}