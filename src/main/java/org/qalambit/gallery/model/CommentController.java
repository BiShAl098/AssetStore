package org.qalambit.gallery.model;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.qalambit.gallery.model.dto.CommentResponse;
import org.qalambit.gallery.model.dto.CreateCommentRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/api/models/{modelId}/comments")
    public Page<CommentResponse> list(
            @PathVariable Long modelId,
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.ASC)
            Pageable pageable) {
        Long viewerId = jwt == null ? null : Long.valueOf(jwt.getSubject());
        return commentService.list(modelId, viewerId, pageable);
    }

    @PostMapping("/api/models/{modelId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse add(@PathVariable Long modelId,
                               @AuthenticationPrincipal Jwt jwt,
                               @Valid @RequestBody CreateCommentRequest request) {
        return commentService.add(modelId, Long.valueOf(jwt.getSubject()), request.content());
    }

    @DeleteMapping("/api/comments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        boolean admin = "ADMIN".equals(jwt.getClaimAsString("role"));
        commentService.delete(id, Long.valueOf(jwt.getSubject()), admin);
    }
}
