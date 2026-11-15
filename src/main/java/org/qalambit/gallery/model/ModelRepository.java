package org.qalambit.gallery.model;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ModelRepository extends JpaRepository<Model, Long> {

    Page<Model> findByVisibility(Visibility visibility, Pageable pageable);

    Page<Model> findByOwnerIdAndVisibility(Long ownerId, Visibility visibility, Pageable pageable);

    Page<Model> findByOwnerId(Long ownerId, Pageable pageable);
}