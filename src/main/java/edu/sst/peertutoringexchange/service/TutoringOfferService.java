package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.entity.TutoringOffer;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional
public class TutoringOfferService {
    private final TutoringOfferRepository repository;
    private final TutorProfileRepository profileRepository;

    public TutoringOfferService(TutoringOfferRepository repository, TutorProfileRepository profileRepository) {
        this.repository = repository; this.profileRepository = profileRepository;
    }

    public TutoringOfferResponse create(TutoringOfferCreateRequest request) {
        requireText(request.title(), "title"); requireText(request.description(), "description"); requireTags(request.topicTags());
        TutorProfile owner = requireOwner(request.ownerId());
        TutoringOffer offer = new TutoringOffer();
        offer.setTitle(request.title()); offer.setDescription(request.description()); offer.setTopicTags(List.copyOf(request.topicTags())); offer.setOwner(owner);
        return toResponse(repository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findAll() { return repository.findAll().stream().map(this::toResponse).toList(); }

    @Transactional(readOnly = true)
    public TutoringOfferResponse findById(Long id) { return toResponse(requireOffer(id)); }

    public TutoringOfferResponse replace(Long id, TutoringOfferReplaceRequest request) {
        TutoringOffer offer = requireOffer(id);
        requireText(request.title(), "title"); requireText(request.description(), "description"); requireTags(request.topicTags());
        offer.setTitle(request.title()); offer.setDescription(request.description()); offer.setTopicTags(List.copyOf(request.topicTags())); offer.setOwner(requireOwner(request.ownerId()));
        return toResponse(repository.save(offer));
    }

    public TutoringOfferResponse patch(Long id, TutoringOfferPatchRequest request) {
        TutoringOffer offer = requireOffer(id);
        if (request.title() != null) { requireText(request.title(), "title"); offer.setTitle(request.title()); }
        if (request.description() != null) { requireText(request.description(), "description"); offer.setDescription(request.description()); }
        if (request.topicTags() != null) { requireTags(request.topicTags()); offer.setTopicTags(List.copyOf(request.topicTags())); }
        if (request.ownerId() != null) offer.setOwner(requireOwner(request.ownerId()));
        return toResponse(repository.save(offer));
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) throw badRequest("tag must not be blank");
        return repository.findDistinctByTag(tag).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<TutoringOfferResponse> findByOwnerId(Long ownerId) {
        requireOwner(ownerId);
        return repository.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
    }

    private TutorProfile requireOwner(Long id) {
        if (id == null) throw badRequest("ownerId must not be null");
        return profileRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found"));
    }
    private TutoringOffer requireOffer(Long id) { return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutoring offer not found")); }
    private void requireText(String value, String field) { if (value == null || value.isBlank()) throw badRequest(field + " must not be blank"); }
    private void requireTags(List<String> tags) { if (tags == null || tags.stream().anyMatch(t -> t == null || t.isBlank())) throw badRequest("topicTags must contain only nonblank tags"); }
    private ResponseStatusException badRequest(String message) { return new ResponseStatusException(HttpStatus.BAD_REQUEST, message); }
    private TutoringOfferResponse toResponse(TutoringOffer o) { return new TutoringOfferResponse(o.getId(), o.getTitle(), o.getDescription(), List.copyOf(o.getTopicTags()), o.getOwner().getId()); }
}
