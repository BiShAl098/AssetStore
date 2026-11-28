package org.qalambit.gallery.model;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.qalambit.gallery.common.PageableGuard;
import org.qalambit.gallery.model.dto.ModelDetailResponse;
import org.qalambit.gallery.model.dto.ModelSummaryResponse;
import org.qalambit.gallery.model.dto.UpdateModelRequest;
import org.qalambit.gallery.model.likes.LikeRepository;
import org.qalambit.gallery.model.likes.LikeResponse;
import org.qalambit.gallery.model.likes.LikeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/models")
@RequiredArgsConstructor
public class ModelController{

    private final ModelService modelService;
    private final LikeService likeService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE )
    @ResponseStatus(HttpStatus.CREATED)
    public ModelDetailResponse upload(@AuthenticationPrincipal Jwt jwt,
                                      @RequestParam String title,
                                      @RequestParam(required = false) String description,
                                      @RequestParam(defaultValue = "PRIVATE") Visibility visibility,
                                      @RequestParam MultipartFile file,
                                      @RequestParam(required = false) MultipartFile thumbnail,
                                      @RequestParam(required = false) List<String> tags
    )
            throws IOException {
        return modelService.create(Long.valueOf(jwt.getSubject()),
                title, description, visibility, file, thumbnail,tags);
    }
//
//    @GetMapping
//    @ResponseStatus(HttpStatus.OK)
//    public Page<ModelSummaryResponse> list(
//            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
//            Pageable pageable) {
//        return modelService.listPublic(pageable);
//    }

    @GetMapping("/{id}")
    public ModelDetailResponse get(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        Long viewerId = jwt == null ? null : Long.valueOf(jwt.getSubject());
        return modelService.get(id, viewerId);
    }



    @GetMapping("/mine")
    public Page<ModelSummaryResponse> mine(
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        PageableGuard.check(pageable);
        return modelService.listMine(Long.valueOf(jwt.getSubject()), pageable);
    }

    @PatchMapping("/{id}")
    public ModelDetailResponse update(@PathVariable Long id,
                                      @AuthenticationPrincipal Jwt jwt,
                                      @Valid @RequestBody UpdateModelRequest request

                                      ) {
        return modelService.update(id, Long.valueOf(jwt.getSubject()), request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        modelService.delete(id, Long.valueOf(jwt.getSubject()));
    }




    @GetMapping
    public Page<ModelSummaryResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) List<String> tags,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        PageableGuard.check(pageable);
        return modelService.listPublic(q, tags, pageable);
    }

    @PutMapping("/{id}/like")
    public LikeResponse like(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return likeService.like(id, Long.valueOf(jwt.getSubject()));
    }

    @DeleteMapping("/{id}/like")
    public LikeResponse unlike(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return likeService.unlike(id, Long.valueOf(jwt.getSubject()));
    }

    }




