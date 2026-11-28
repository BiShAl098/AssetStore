package org.qalambit.gallery.model;

import jakarta.persistence.Entity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;

public interface ModelRepository extends JpaRepository<Model, Long> {

    @EntityGraph(attributePaths = "owner")
    Page<Model> findByOwnerIdAndVisibility(Long ownerId, Visibility visibility, Pageable pageable);

    @EntityGraph(attributePaths = "owner")
    Page<Model> findByOwnerId(Long ownerId, Pageable pageable);

    @EntityGraph(attributePaths = "owner")
    Page<Model> findByVisibility(Visibility visibility, Pageable pageable);

    @EntityGraph(attributePaths = "owner")
    @Query(value = """
        select m from Model m
        where m.visibility = :visibility
          and lower(m.title) like lower(concat('%', :q, '%'))
          and (:tagCount = 0 or (select count(t) from m.tags t where t.name in :tags)= :tagCount)
        """)
    Page<Model> search(@Param("visibility") Visibility visibility,
                       @Param("q") String q,
                       @Param("tags") Collection<String> tags,
                       @Param("tagCount") long tagCount,
                       Pageable pageable);

}