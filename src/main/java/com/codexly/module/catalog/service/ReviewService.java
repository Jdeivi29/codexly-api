package com.codexly.module.catalog.service;

import com.codexly.common.exception.NotFoundException;
import com.codexly.common.util.SecurityUtil;
import com.codexly.module.catalog.dto.ReviewDto;
import com.codexly.module.catalog.entity.CaReviewEntity;
import com.codexly.module.catalog.repository.CaReviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final CaReviewRepository reviewRepository;
    private final SecurityUtil        securityUtil;

    @Transactional(readOnly = true)
    public List<ReviewDto> findByProduct(UUID productId) {
        return reviewRepository.findByProductIdAndIsActiveTrue(productId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ReviewDto findById(UUID id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public ReviewDto create(ReviewDto dto) {
        UUID actor = securityUtil.getCurrentUserId();
        CaReviewEntity entity = CaReviewEntity.builder()
                .productId(dto.getProductId())
                .customerId(dto.getCustomerId())
                .authorName(dto.getAuthorName())
                .rating(dto.getRating())
                .title(dto.getTitle())
                .body(dto.getBody())
                .helpful(0)
                .notHelpful(0)
                .isVerified(dto.getIsVerified() != null ? dto.getIsVerified() : false)
                .build();
        entity.setCreatedBy(actor);
        entity.setUpdatedBy(actor);
        return toDto(reviewRepository.save(entity));
    }

    @Transactional
    public ReviewDto update(UUID id, ReviewDto dto) {
        CaReviewEntity entity = findEntity(id);
        entity.setRating(dto.getRating());
        entity.setTitle(dto.getTitle());
        entity.setBody(dto.getBody());
        entity.setIsVerified(dto.getIsVerified() != null ? dto.getIsVerified() : entity.getIsVerified());
        entity.setUpdatedBy(securityUtil.getCurrentUserId());
        return toDto(reviewRepository.save(entity));
    }

    @Transactional
    public void delete(UUID id) {
        findEntity(id);
        reviewRepository.deleteById(id);
    }

    private CaReviewEntity findEntity(UUID id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Review not found"));
    }

    private ReviewDto toDto(CaReviewEntity e) {
        return ReviewDto.builder()
                .id(e.getId())
                .productId(e.getProductId())
                .customerId(e.getCustomerId())
                .authorName(e.getAuthorName())
                .rating(e.getRating())
                .title(e.getTitle())
                .body(e.getBody())
                .helpful(e.getHelpful())
                .notHelpful(e.getNotHelpful())
                .isVerified(e.getIsVerified())
                .build();
    }
}
