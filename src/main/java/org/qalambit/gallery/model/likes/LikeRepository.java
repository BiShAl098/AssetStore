package org.qalambit.gallery.model.likes;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface LikeRepository extends JpaRepository<ModelLike, Long> {

    boolean existsByUserIdAndModelId(Long userId, Long modelId);

    long countByModelId(Long modelId);

    @Modifying
    @Query("delete from ModelLike l where l.userId = :userId and l.modelId = :modelId")
    void remove(@Param("userId") Long userId, @Param("modelId") Long modelId);

    // like counts for a whole page of models in ONE query
    @Query("select l.modelId, count(l) from ModelLike l where l.modelId in :ids group by l.modelId")
    List<Object[]> countForModels(@Param("ids") Collection<Long> ids);
}
