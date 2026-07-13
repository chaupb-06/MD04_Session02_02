package com.example.productservice.service.Impl;

import com.example.productservice.dto.request.CreateProductRequest;
import com.example.productservice.dto.response.ProductResponseDTO;
import com.example.productservice.entity.Product;
import com.example.productservice.exception.ResourceNotFoundException;
import com.example.productservice.repository.ProductRepository;
import com.example.productservice.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;

    @Override
    public List<ProductResponseDTO> findAll() {
        List<Product> products = productRepository.findAll();
        return products.stream()
                .map(product -> ProductResponseDTO.builder()
                        .id(product.getId())
                        .name(product.getName())
                        .sellPrice(product.getSellPrice())
                        .build()
                ).toList();
    }

    @Override
    public ProductResponseDTO createProduct(CreateProductRequest createProductRequest) {
        if (productRepository.existsBySku(createProductRequest.getSku())) {
            throw new IllegalArgumentException("Product with sku " + createProductRequest.getSku() + " already exists");
        }
        Product product = Product.builder()
                .name(createProductRequest.getName())
                .sku(createProductRequest.getSku())
                .importPrice(createProductRequest.getImportPrice())
                .sellPrice(createProductRequest.getSellPrice())
                .stockQuantity(createProductRequest.getStockQuantity())
                .build();
        productRepository.save(product);
        return ProductResponseDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .sellPrice(product.getSellPrice())
                .build();
    }

    @Override
    public ProductResponseDTO findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product with id " + id + " not found"));
        return ProductResponseDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .sellPrice(product.getSellPrice())
                .build();
    }
}
