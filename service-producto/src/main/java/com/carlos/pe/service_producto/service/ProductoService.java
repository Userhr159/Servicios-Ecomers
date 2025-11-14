package com.carlos.pe.service_producto.service;

import com.carlos.pe.service_producto.dto.ProductoDTO;
import com.carlos.pe.service_producto.dto.ProductoRequestDTO;
import com.carlos.pe.service_producto.dto.ProductoResponseDTO;

import java.util.List;

public interface ProductoService {
    ProductoResponseDTO crearProducto(ProductoRequestDTO dto);
    ProductoDTO obtenerProducto(Long id);
    List<ProductoDTO> listarProductos();

    // Nuevos métodos
    ProductoResponseDTO actualizarProducto(Long id, ProductoRequestDTO dto);
    void eliminarProducto(Long id);

    // Nuevo método
    List<ProductoDTO> buscarProductosAvanzado(String query);
}
