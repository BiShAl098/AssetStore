package org.qalambit.gallery.model.likes;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.qalambit.gallery.model.Model;
import org.qalambit.gallery.model.ModelRepository;
import org.qalambit.gallery.model.Visibility;
import org.qalambit.gallery.model.dto.ModelSummaryResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LikeService {

    private final LikeRepository likeRepository;
    private final ModelRepository modelRepository;

    @Transactional
    public LikeResponse like(Long modelId, Long userId) {
        assertVisible(modelId, userId);
        if (!likeRepository.existsByUserIdAndModelId(userId, modelId)) {
            ModelLike like = new ModelLike();
            like.setUserId(userId);
            like.setModelId(modelId);
            try {
                likeRepository.saveAndFlush(like);
            } catch (DataIntegrityViolationException e) {
                // two requests raced; the unique constraint already made it a like
            }
        }
        return new LikeResponse(true, likeRepository.countByModelId(modelId));
    }

    @Transactional
    public LikeResponse unlike(Long modelId, Long userId) {
        likeRepository.remove(userId, modelId);
        return new LikeResponse(false, likeRepository.countByModelId(modelId));
    }

    private void assertVisible(Long modelId, Long userId) {
        Model m = modelRepository.findById(modelId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Model not found"));
        boolean owner = m.getOwner().getId().equals(userId);
        if (m.getVisibility() == Visibility.PRIVATE && !owner) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Model not found");
        }
    }



}
