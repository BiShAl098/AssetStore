package org.qalambit.gallery.model;

import lombok.RequiredArgsConstructor;
import org.qalambit.gallery.model.dto.CommentResponse;
import org.qalambit.gallery.user.User;
import org.qalambit.gallery.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final ModelAccess modelAccess;

    @Transactional(readOnly = true)
    public Page<CommentResponse> list(Long modelId, Long viewerId, Pageable pageable) {
        modelAccess.requireVisible(modelId, viewerId);
        return commentRepository.findByModelId(modelId, pageable).map(this::toResponse);
    }

    @Transactional
    public CommentResponse add(Long modelId, Long userId, String content) {
        modelAccess.requireVisible(modelId, userId);
        User author = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        Comment c = new Comment();
        c.setModelId(modelId);
        c.setAuthor(author);
        c.setContent(content.trim());
        return toResponse(commentRepository.saveAndFlush(c));
    }

    @Transactional
    public void delete(Long commentId, Long userId, boolean isAdmin) {
        Comment c = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found"));
        if (!isAdmin && !c.getAuthor().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your comment");
        }
        commentRepository.delete(c);
    }

    private CommentResponse toResponse(Comment c) {
        return new CommentResponse(c.getId(), c.getContent(),
                new CommentResponse.AuthorInfo(c.getAuthor().getId(), c.getAuthor().getUsername()),
                c.getCreatedAt());
    }
}
