package org.qalambit.gallery.model;

import lombok.RequiredArgsConstructor;
import org.qalambit.gallery.model.dto.ModelDetailResponse;
import org.qalambit.gallery.model.dto.ModelSummaryResponse;
import org.qalambit.gallery.model.dto.UpdateModelRequest;
import org.qalambit.gallery.storage.StorageService;
import org.qalambit.gallery.user.User;
import org.qalambit.gallery.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ModelService {

    private static final long MAX_MODEL_SIZE = 50L * 1024 * 1024;

    private final ModelRepository modelRepository;
    private final UserRepository userRepository;
    private final StorageService storageService;
    private final TagRepository tagRepository;

    @Transactional
    public ModelDetailResponse create(Long ownerId, String title, String description,
                                      Visibility visibility, MultipartFile file,
                                      MultipartFile thumbnail, List<String> tags) throws IOException {

        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Model file is required");
        }
        String name = file.getOriginalFilename();
        if (name == null || !name.toLowerCase().endsWith(".glb")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only .glb files are allowed");
        }
        if (file.getSize() > MAX_MODEL_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File too large");
        }

        User owner = userRepository.getReferenceById(ownerId);

        String fileKey = storageService.upload(file, "models");
        String thumbKey = null;
        if (thumbnail != null && !thumbnail.isEmpty()) {
            thumbKey = storageService.upload(thumbnail, "thumbnails");
        }

        Model model = new Model();
        model.setOwner(owner);
        model.setTitle(title);
        model.setDescription(description);
        model.setVisibility(visibility);
        model.setFileKey(fileKey);
        model.setThumbnailKey(thumbKey);
        model.setTags(resolveTags(tags));

        Model saved = modelRepository.save(model);
        return toDetail(saved, owner.getUsername(), ownerId);
    }

    private ModelDetailResponse toDetail(Model m, String ownerUsername, Long ownerId) {
        return new ModelDetailResponse(
                m.getId(), m.getTitle(), m.getDescription(),
                toUrl(m.getFileKey()), toUrl(m.getThumbnailKey()),
                m.getVisibility(), new ModelDetailResponse.OwnerInfo(ownerId, ownerUsername) , m.getCreatedAt(),
                tagNames(m));
    }

    private ModelSummaryResponse toSummary(Model m) {
        return new ModelSummaryResponse(
                m.getId(), m.getTitle(), toUrl(m.getThumbnailKey()),
                m.getVisibility(), m.getOwner().getUsername(), m.getCreatedAt(),
                tagNames(m));
    }

    @Transactional(readOnly = true)
    public Page<ModelSummaryResponse> listPublic(String q, List<String> tags, Pageable pageable) {
        String query = q == null ? "" : q.trim();

        Set<String> clean = tags == null ? Set.of() : tags.stream()
                .filter(Objects::nonNull)
                .map(s -> s.trim().toLowerCase())
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
        if (clean.size() > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Max 10 tags");
        }

        // empty IN lists can be fragile, so pass a dummy value when no tags are selected
        Collection<String> tagParam = clean.isEmpty() ? List.of("") : clean;

        return modelRepository.search(Visibility.PUBLIC, query, tagParam, clean.size(), pageable)
                .map(this::toSummary);
    }

    @Transactional(readOnly = true)
    public ModelDetailResponse get(Long id, Long viewerId) {
        Model m = modelRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Model not found"));

        boolean isOwner = viewerId != null && m.getOwner().getId().equals(viewerId);
        if (m.getVisibility() == Visibility.PRIVATE && !isOwner) {
            // 404, not 403, so we don't reveal that a private model exists
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Model not found");
        }
        return toDetail(m, m.getOwner().getUsername(), m.getOwner().getId());
    }


    private String toUrl(String key) {
        return key == null ? null : storageService.presignedUrl(key);
    }



    @Transactional(readOnly = true)
    public Page<ModelSummaryResponse> listMine(Long ownerId, Pageable pageable) {
        return modelRepository.findByOwnerId(ownerId, pageable).map(this::toSummary);
    }

    @Transactional
    public ModelDetailResponse update(Long id, Long userId, UpdateModelRequest req) {
        Model m = getOwned(id, userId);
        if (req.title() != null) m.setTitle(req.title());
        if (req.description() != null) m.setDescription(req.description());
        if (req.visibility() != null) m.setVisibility(req.visibility());
        if (req.tags() != null) m.setTags(resolveTags(req.tags()));
        return toDetail(m, m.getOwner().getUsername(), userId);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        Model m = getOwned(id, userId);
        String fileKey = m.getFileKey();
        String thumbKey = m.getThumbnailKey();
        modelRepository.delete(m);

        // delete files only after the DB commit succeeded
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                storageService.delete(fileKey);
                if (thumbKey != null) storageService.delete(thumbKey);
            }
        });
    }

    private Model getOwned(Long id, Long userId) {
        Model m = modelRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Model not found"));
        if (!m.getOwner().getId().equals(userId)) {
            // hide private models from non-owners, but say "forbidden" for public ones
            HttpStatus status = m.getVisibility() == Visibility.PRIVATE
                    ? HttpStatus.NOT_FOUND : HttpStatus.FORBIDDEN;
            throw new ResponseStatusException(status, "Not allowed");
        }
        return m;
    }


    private Set<Tag> resolveTags(List<String> names) {
        if (names == null) return new HashSet<>();

        Set<String> clean = names.stream()
                .filter(Objects::nonNull)
                .map(s -> s.trim().toLowerCase())
                .filter(s -> !s.isEmpty() && s.length() <= 30)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (clean.size() > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Max 10 tags");
        }

        Map<String, Tag> existing = tagRepository.findByNameIn(clean).stream()
                .collect(Collectors.toMap(Tag::getName, t-> t));

        Set<Tag> result = new HashSet<>();
        for (String name : clean) {
            Tag tag = existing.get(name);
            if (tag == null) {
                tag = new Tag();
                tag.setName(name);
                tag = tagRepository.save(tag);
            }
            result.add(tag);
        }
        return result;
    }

    private List<String> tagNames(Model m) {
        return m.getTags().stream().map(Tag::getName).sorted().toList();
    }



}
