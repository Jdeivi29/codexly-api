package com.codexly.module.catalog.service;

import com.codexly.common.exception.ConflictException;
import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.catalog.dto.*;
import com.codexly.module.catalog.entity.CaProductDescriptionEntity;
import com.codexly.module.catalog.entity.CaProductEntity;
import com.codexly.module.catalog.entity.CaProductSpecOptionEntity;
import com.codexly.module.catalog.entity.CaProductSpecTypeEntity;
import com.codexly.module.catalog.entity.CaReviewEntity;
import com.codexly.module.catalog.entity.CaVariantEntity;
import com.codexly.module.catalog.record.ProductSpecRow;
import com.codexly.module.catalog.record.ProductSummaryRow;
import com.codexly.module.catalog.repository.*;
import com.codexly.module.inventory.record.StockDetailRow;
import com.codexly.module.inventory.repository.InStockRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final CaProductRepository            productRepository;
    private final CaProductDescriptionRepository descriptionRepository;
    private final CaProductSpecTypeRepository    productSpecTypeRepository;
    private final CaProductSpecOptionRepository  productSpecOptionRepository;
    private final CaVariantRepository            variantRepository;
    private final CaVariantImageRepository       variantImageRepository;
    private final CaReviewRepository             reviewRepository;
    private final CaSpecTypeRepository           specTypeRepository;
    private final CaSpecOptionRepository         specOptionRepository;
    private final InStockRepository              stockRepository;
    private final SecurityUtil                   securityUtil;

    @Transactional(readOnly = true)
    public List<ProductSummaryDto> findAllActive() {
        return productRepository.findAllActive().stream().map(this::toSummaryDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductSummaryDto> findBySubcategory(UUID subcategoryId) {
        return productRepository.findBySubcategory(subcategoryId).stream().map(this::toSummaryDto).toList();
    }

    @Transactional(readOnly = true)
    public ProductDetailDto findBySlug(String slug) {
        CaProductEntity product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new NotFoundException("Product not found: " + slug));
        UUID productId = product.getId();

        List<ProductDescriptionDto> descriptions = descriptionRepository
                .findByProductIdOrderBySortOrder(productId).stream()
                .map(d -> ProductDescriptionDto.builder()
                        .id(d.getId()).productId(d.getProductId())
                        .title(d.getTitle()).body(d.getBody()).sortOrder(d.getSortOrder())
                        .build())
                .toList();

        List<SpecGroupDto> specs = new java.util.ArrayList<>(
                productSpecTypeRepository.findSpecsByProductId(productId).stream()
                        .collect(Collectors.groupingBy(
                                r -> r.getSpecTypeId().toString(),
                                java.util.LinkedHashMap::new,
                                Collectors.collectingAndThen(Collectors.toList(), (List<ProductSpecRow> rows) ->
                                        SpecGroupDto.builder()
                                                .specType(rows.get(0).getSpecTypeName())
                                                .unit(rows.get(0).getUnit())
                                                .options(rows.stream().map(ProductSpecRow::getSpecOptionValue).toList())
                                                .build())
                        )).values());

        List<StockDetailRow> allStock = stockRepository.findDetailsByProduct(productId);
        Map<UUID, List<StockDetailRow>> stockByVariant = allStock.stream()
                .collect(Collectors.groupingBy(StockDetailRow::getVariantId));

        List<CaVariantEntity> variants = variantRepository.findByProductId(productId);
        List<ProductVariantDetailDto> variantDtos = variants.stream().map(v -> {
            List<StockDetailRow> vStock = stockByVariant.getOrDefault(v.getId(), List.of());
            long totalStock = vStock.stream().mapToLong(StockDetailRow::getAvailableQuantity).sum();

            List<VariantStockDto> stockDtos = vStock.stream().map(s -> VariantStockDto.builder()
                    .warehouseId(s.getWarehouseId())
                    .warehouseName(s.getWarehouseName())
                    .availableQuantity(s.getAvailableQuantity())
                    .reservedQuantity(s.getReservedQuantity())
                    .status(s.getStatus())
                    .build()).toList();

            List<VariantImageDto> images = variantImageRepository
                    .findByVariantIdOrderBySortOrder(v.getId()).stream()
                    .map(i -> VariantImageDto.builder()
                            .id(i.getId()).variantId(i.getVariantId())
                            .url(i.getUrl()).sortOrder(i.getSortOrder())
                            .build())
                    .toList();

            return ProductVariantDetailDto.builder()
                    .id(v.getId()).sku(v.getSku()).barcode(v.getBarcode())
                    .name(v.getName()).salePrice(v.getSalePrice()).weight(v.getWeight())
                    .isActive(v.getIsActive()).totalStock(totalStock)
                    .stock(stockDtos).images(images)
                    .build();
        }).toList();

        List<ReviewDto> reviews = reviewRepository.findByProductIdAndIsActiveTrue(productId).stream()
                .map(r -> ReviewDto.builder()
                        .id(r.getId()).productId(r.getProductId()).customerId(r.getCustomerId())
                        .authorName(r.getAuthorName()).rating(r.getRating())
                        .title(r.getTitle()).body(r.getBody())
                        .helpful(r.getHelpful()).notHelpful(r.getNotHelpful())
                        .isVerified(r.getIsVerified())
                        .build())
                .toList();

        double avgRating = reviews.stream().mapToInt(r -> r.getRating()).average().orElse(0.0);
        long totalStock = allStock.stream().mapToLong(StockDetailRow::getAvailableQuantity).sum();

        return ProductDetailDto.builder()
                .id(product.getId()).name(product.getName()).slug(product.getSlug())
                .description(product.getDescription())
                .salePrice(product.getSalePrice()).discountPrice(product.getDiscountPrice())
                .hasDiscount(product.getHasDiscount()).discountPercentage(product.getDiscountPercentage())
                .hasWarranty(product.getHasWarranty()).warrantyMonths(product.getWarrantyMonths())
                .isSerialized(product.getIsSerialized()).tags(product.getTags())
                .totalStock(totalStock)
                .averageRating(Math.round(avgRating * 10.0) / 10.0)
                .reviewCount(reviews.size())
                .descriptions(descriptions).specs(specs)
                .variants(variantDtos).reviews(reviews)
                .build();
    }

    @Transactional(readOnly = true)
    public ProductDto findById(UUID id) {
        CaProductEntity entity = findEntity(id);
        List<ProductDescriptionDto> descriptions = descriptionRepository
                .findByProductIdOrderBySortOrder(id).stream()
                .map(d -> ProductDescriptionDto.builder()
                        .id(d.getId())
                        .productId(d.getProductId())
                        .title(d.getTitle())
                        .body(d.getBody())
                        .sortOrder(d.getSortOrder())
                        .build())
                .toList();

        List<UUID> specTypeIds = productSpecTypeRepository.findByProductId(id).stream()
                .map(CaProductSpecTypeEntity::getSpecTypeId).toList();

        List<UUID> specOptionIds = productSpecOptionRepository.findByProductId(id).stream()
                .map(CaProductSpecOptionEntity::getSpecOptionId).toList();

        return toDto(entity, descriptions, specTypeIds, specOptionIds);
    }

    @Transactional
    public ProductDto create(ProductDto dto) {
        if (productRepository.existsByName(dto.getName()))
            throw new ConflictException("Product already exists: " + dto.getName());
        if (productRepository.existsBySlug(dto.getSlug()))
            throw new ConflictException("Slug already in use: " + dto.getSlug());

        UUID actor = securityUtil.getCurrentUserId();
        CaProductEntity entity = buildEntity(dto, actor);
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        CaProductEntity saved = productRepository.save(entity);

        saveRelations(saved.getId(), dto, actor);

        return findById(saved.getId());
    }

    @Transactional
    public ProductDto update(UUID id, ProductDto dto) {
        CaProductEntity entity = findEntity(id);
        UUID actor = securityUtil.getCurrentUserId();

        entity.setName(dto.getName());
        entity.setSlug(dto.getSlug());
        entity.setDescription(dto.getDescription());
        entity.setSubcategoryId(dto.getSubcategoryId());
        entity.setBrandId(dto.getBrandId());
        entity.setSupplierId(dto.getSupplierId());
        entity.setSalePrice(dto.getSalePrice());
        entity.setDiscountPrice(dto.getDiscountPrice());
        entity.setHasDiscount(dto.getHasDiscount() != null ? dto.getHasDiscount() : false);
        entity.setDiscountPercentage(dto.getDiscountPercentage());
        entity.setHasWarranty(dto.getHasWarranty() != null ? dto.getHasWarranty() : false);
        entity.setWarrantyMonths(dto.getWarrantyMonths());
        entity.setIsSerialized(dto.getIsSerialized() != null ? dto.getIsSerialized() : false);
        entity.setTags(dto.getTags() != null ? dto.getTags() : new String[0]);
        entity.setCommission(dto.getCommission());
        entity.setUpdatedBy(actor);
        productRepository.save(entity);

        descriptionRepository.deleteByProductId(id);
        productSpecTypeRepository.deleteByProductId(id);
        productSpecOptionRepository.deleteByProductId(id);
        saveRelations(id, dto, actor);

        return findById(id);
    }

    @Transactional
    public void delete(UUID id) {
        findEntity(id);
        productRepository.deleteById(id);
    }

    private void saveRelations(UUID productId, ProductDto dto, UUID actor) {
        if (dto.getDescriptions() != null) {
            dto.getDescriptions().forEach(d -> {
                CaProductDescriptionEntity desc = CaProductDescriptionEntity.builder()
                        .productId(productId)
                        .title(d.getTitle())
                        .body(d.getBody())
                        .sortOrder(d.getSortOrder() != null ? d.getSortOrder() : 0)
                        .build();
                desc.setCreatedBy(actor);
                desc.setUpdatedBy(actor);
                descriptionRepository.save(desc);
            });
        }

        if (dto.getSpecTypeIds() != null) {
            dto.getSpecTypeIds().forEach(specTypeId -> {
                if (!productSpecTypeRepository.existsByProductIdAndSpecTypeId(productId, specTypeId)) {
                    CaProductSpecTypeEntity pst = CaProductSpecTypeEntity.builder()
                            .productId(productId)
                            .specTypeId(specTypeId)
                            .build();
                    productSpecTypeRepository.save(pst);
                }
            });
        }

        if (dto.getSpecOptionIds() != null) {
            dto.getSpecOptionIds().forEach(specOptionId -> {
                CaProductSpecOptionEntity pso = CaProductSpecOptionEntity.builder()
                        .productId(productId)
                        .specOptionId(specOptionId)
                        .build();
                productSpecOptionRepository.save(pso);
            });
        }
    }

    private CaProductEntity findEntity(UUID id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found"));
    }

    private CaProductEntity buildEntity(ProductDto dto, UUID actor) {
        return CaProductEntity.builder()
                .name(dto.getName())
                .slug(dto.getSlug())
                .description(dto.getDescription())
                .subcategoryId(dto.getSubcategoryId())
                .brandId(dto.getBrandId())
                .supplierId(dto.getSupplierId())
                .salePrice(dto.getSalePrice())
                .discountPrice(dto.getDiscountPrice())
                .hasDiscount(dto.getHasDiscount() != null ? dto.getHasDiscount() : false)
                .discountPercentage(dto.getDiscountPercentage())
                .hasWarranty(dto.getHasWarranty() != null ? dto.getHasWarranty() : false)
                .warrantyMonths(dto.getWarrantyMonths())
                .isSerialized(dto.getIsSerialized() != null ? dto.getIsSerialized() : false)
                .tags(dto.getTags() != null ? dto.getTags() : new String[0])
                .commission(dto.getCommission())
                .build();
    }

    private ProductSummaryDto toSummaryDto(ProductSummaryRow r) {
        return ProductSummaryDto.builder()
                .productId(r.getProductId())
                .name(r.getName())
                .slug(r.getSlug())
                .salePrice(r.getSalePrice())
                .discountPrice(r.getDiscountPrice())
                .hasDiscount(r.getHasDiscount())
                .discountPercentage(r.getDiscountPercentage())
                .commission(r.getCommission())
                .isActive(r.getIsActive())
                .brandName(r.getBrandName())
                .supplierName(r.getSupplierName())
                .subcategoryName(r.getSubcategoryName())
                .categoryName(r.getCategoryName())
                .imageUrl(r.getImageUrl())
                .totalStock(r.getTotalStock())
                .build();
    }

    private ProductDto toDto(CaProductEntity e, List<ProductDescriptionDto> descriptions,
                             List<UUID> specTypeIds, List<UUID> specOptionIds) {
        return ProductDto.builder()
                .id(e.getId())
                .name(e.getName())
                .slug(e.getSlug())
                .description(e.getDescription())
                .subcategoryId(e.getSubcategoryId())
                .brandId(e.getBrandId())
                .supplierId(e.getSupplierId())
                .salePrice(e.getSalePrice())
                .discountPrice(e.getDiscountPrice())
                .hasDiscount(e.getHasDiscount())
                .discountPercentage(e.getDiscountPercentage())
                .hasWarranty(e.getHasWarranty())
                .warrantyMonths(e.getWarrantyMonths())
                .isSerialized(e.getIsSerialized())
                .tags(e.getTags())
                .commission(e.getCommission())
                .isActive(e.getIsActive())
                .descriptions(descriptions)
                .specTypeIds(specTypeIds)
                .specOptionIds(specOptionIds)
                .build();
    }
}
