package com.vcarrin87.product.service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.vcarrin87.product.models.EntityType;
import com.vcarrin87.product.models.Keys;
import com.vcarrin87.product.models.ProductItemModel;
import com.vcarrin87.product.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductItemModel upsertProduct(ProductItemModel product) {
        UUID productId = product.getProductId() != null ? product.getProductId() : UUID.randomUUID();
        ProductItemModel newProduct = ProductItemModel.builder()
                .pKey(Keys.productPk(productId.toString()))
                .sKey(Keys.productDetailSk())
                .entityType(EntityType.PRODUCT.name())
                .productId(productId)
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .build();
        productRepository.save(newProduct);
        return newProduct;
    }

    public ProductItemModel getProductById(UUID id) {
        return productRepository.findById(id);
    }

    public List<ProductItemModel> getProductsByIds(List<UUID> productIds) {
        return productIds.stream().map(this::getProductById).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public boolean deleteProduct(UUID id) {
        return productRepository.deleteById(id);
    }

    public List<ProductItemModel> getAllProducts() {
        return productRepository.findAll();
    }
}
