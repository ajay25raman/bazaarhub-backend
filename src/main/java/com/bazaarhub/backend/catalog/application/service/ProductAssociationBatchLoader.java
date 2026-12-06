package com.bazaarhub.backend.catalog.application.service;

import com.bazaarhub.backend.catalog.application.dto.response.ProductDetailResponse;
import com.bazaarhub.backend.catalog.application.dto.response.ProductSummaryResponse;
import com.bazaarhub.backend.catalog.application.mapper.ProductMapper;
import com.bazaarhub.backend.catalog.infrastructure.persistence.entity.ProductEntity;
import com.bazaarhub.backend.catalog.infrastructure.persistence.entity.ProductImageEntity;
import com.bazaarhub.backend.catalog.infrastructure.persistence.entity.ProductVariantEntity;
import com.bazaarhub.backend.catalog.infrastructure.persistence.repository.SpringDataProductImageRepository;
import com.bazaarhub.backend.catalog.infrastructure.persistence.repository.SpringDataProductVariantRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Shared batch loader fetching product images and variants in bulk IN queries
 * to eliminate N+1 lazy collection queries across catalog and search listings.
 */
@Component
public class ProductAssociationBatchLoader {

    private final SpringDataProductImageRepository imageRepository;
    private final SpringDataProductVariantRepository variantRepository;

    public ProductAssociationBatchLoader(SpringDataProductImageRepository imageRepository,
                                         SpringDataProductVariantRepository variantRepository) {
        this.imageRepository = imageRepository;
        this.variantRepository = variantRepository;
    }

    public Page<ProductSummaryResponse> toSummaryPage(Page<ProductEntity> page) {
        List<ProductEntity> products = page.getContent();
        if (products.isEmpty()) {
            return page.map(ProductMapper::toSummary);
        }
        Map<Long, List<ProductImageEntity>> imagesByProductId = loadImagesByProductId(products);
        Map<Long, List<ProductVariantEntity>> variantsByProductId = loadVariantsByProductId(products);
        return page.map(product -> ProductMapper.toSummary(
                product,
                imagesByProductId.getOrDefault(product.getId(), Collections.emptyList()),
                variantsByProductId.getOrDefault(product.getId(), Collections.emptyList())
        ));
    }

    public ProductDetailResponse toDetail(ProductEntity product) {
        if (product == null) {
            return null;
        }
        List<ProductImageEntity> images = loadImagesForProduct(product.getId());
        List<ProductVariantEntity> variants = loadVariantsForProduct(product.getId());
        return ProductMapper.toDetail(product, images, variants);
    }

    public Map<Long, List<ProductImageEntity>> loadImagesByProductId(List<ProductEntity> products) {
        if (products == null || products.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Long> productIds = products.stream().map(ProductEntity::getId).toList();
        return imageRepository.findByProductIdInOrderByProductIdAscDisplayOrderAscIdAsc(productIds)
                .stream()
                .collect(Collectors.groupingBy(img -> img.getProduct().getId()));
    }

    public Map<Long, List<ProductVariantEntity>> loadVariantsByProductId(List<ProductEntity> products) {
        if (products == null || products.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Long> productIds = products.stream().map(ProductEntity::getId).toList();
        return variantRepository.findByProductIdInOrderByProductIdAscIdAsc(productIds)
                .stream()
                .collect(Collectors.groupingBy(variant -> variant.getProduct().getId()));
    }

    public List<ProductImageEntity> loadImagesForProduct(Long productId) {
        if (productId == null) {
            return Collections.emptyList();
        }
        return imageRepository.findByProductIdOrderByDisplayOrderAscIdAsc(productId);
    }

    public List<ProductVariantEntity> loadVariantsForProduct(Long productId) {
        if (productId == null) {
            return Collections.emptyList();
        }
        return variantRepository.findByProductId(productId);
    }
}
