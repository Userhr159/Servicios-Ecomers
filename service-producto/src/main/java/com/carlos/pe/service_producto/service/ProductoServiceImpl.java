package com.carlos.pe.service_producto.service;

import com.carlos.pe.service_producto.dto.ProductoDTO;
import com.carlos.pe.service_producto.dto.ProductoRequestDTO;
import com.carlos.pe.service_producto.dto.ProductoResponseDTO;
import com.carlos.pe.service_producto.entity.Producto;
import com.carlos.pe.service_producto.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository productoRepository;

    @Override
    public ProductoResponseDTO crearProducto(ProductoRequestDTO dto) {
        Producto producto = Producto.builder()
                .nombre(dto.getNombre())
                .descripcion(dto.getDescripcion())
                .precio(dto.getPrecio())
                .stock(dto.getStock())
                .build();

        productoRepository.save(producto);

        return ProductoResponseDTO.builder()
                .id(producto.getId())
                .nombre(producto.getNombre())
                .mensaje("Producto creado correctamente")
                .build();
    }

    @Override
    public ProductoDTO obtenerProducto(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        return mapToDTO(producto);
    }

    @Override
    public List<ProductoDTO> listarProductos() {
        return productoRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private ProductoDTO mapToDTO(Producto producto) {
        return ProductoDTO.builder()
                .id(producto.getId())
                .nombre(producto.getNombre())
                .descripcion(producto.getDescripcion())
                .precio(producto.getPrecio())
                .stock(producto.getStock())
                .build();
    }
    @Override
    public ProductoResponseDTO actualizarProducto(Long id, ProductoRequestDTO dto) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));

        producto.setNombre(dto.getNombre());
        producto.setDescripcion(dto.getDescripcion());
        producto.setPrecio(dto.getPrecio());
        producto.setStock(dto.getStock());

        productoRepository.save(producto);

        return ProductoResponseDTO.builder()
                .id(producto.getId())
                .nombre(producto.getNombre())
                .mensaje("Producto actualizado correctamente")
                .build();
    }

    @Override
    public List<ProductoDTO> buscarProductosAvanzado(String query) {
        // Separar la query por espacios para palabras clave
        String[] keywords = query.split("\\s+");
        Set<Producto> resultados = new HashSet<>();

        for (String keyword : keywords) {
            resultados.addAll(productoRepository.searchByKeyword(keyword));
        }

        return resultados.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }



    @Override
    public void eliminarProducto(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new RuntimeException("Producto no encontrado");
        }
        productoRepository.deleteById(id);
    }


}
