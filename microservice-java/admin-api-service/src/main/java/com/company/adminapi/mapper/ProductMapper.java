package com.company.adminapi.mapper;

import org.springframework.stereotype.Component;

import com.company.adminapi.domain.entity.Product;
import com.company.adminapi.dto.response.ProductResponse;

@Component
public class ProductMapper {

    public ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.isActive(),
                product.getCreatedAt()
        );
    }
}