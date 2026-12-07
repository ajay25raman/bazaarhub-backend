package com.bazaarhub.backend.review.infrastructure.persistence.repository;

import com.bazaarhub.backend.review.infrastructure.persistence.entity.ReviewImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpringDataReviewImageRepository extends JpaRepository<ReviewImageEntity, Long> {

    List<ReviewImageEntity> findByReviewIdOrderByDisplayOrderAscIdAsc(Long reviewId);

    void deleteByReviewId(Long reviewId);
}
