package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.entity.TutorProfile;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional
public class TutorProfileService {
    private final TutorProfileRepository repository;

    public TutorProfileService(TutorProfileRepository repository) { this.repository = repository; }

    public TutorProfileResponse create(TutorProfileCreateRequest request) {
        requireText(request.name(), "name"); requireEmail(request.email()); requireText(request.bio(), "bio");
        requireTags(request.subjectTags(), "subjectTags");
        ensureEmailAvailable(request.email(), null);
        TutorProfile profile = new TutorProfile();
        profile.setName(request.name()); profile.setEmail(request.email().trim()); profile.setBio(request.bio());
        profile.setSubjectTags(List.copyOf(request.subjectTags()));
        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> findAll() { return repository.findAll().stream().map(this::toResponse).toList(); }

    @Transactional(readOnly = true)
    public TutorProfileResponse findById(Long id) { return toResponse(requireProfile(id)); }

    public TutorProfileResponse replace(Long id, TutorProfileReplaceRequest request) {
        TutorProfile profile = requireProfile(id);
        requireText(request.name(), "name"); requireEmail(request.email()); requireText(request.bio(), "bio"); requireTags(request.subjectTags(), "subjectTags");
        ensureEmailAvailable(request.email(), id);
        profile.setName(request.name()); profile.setEmail(request.email().trim()); profile.setBio(request.bio()); profile.setSubjectTags(List.copyOf(request.subjectTags()));
        return toResponse(repository.save(profile));
    }

    public TutorProfileResponse patch(Long id, TutorProfilePatchRequest request) {
        TutorProfile profile = requireProfile(id);
        if (request.name() != null) { requireText(request.name(), "name"); profile.setName(request.name()); }
        if (request.email() != null) { requireEmail(request.email()); ensureEmailAvailable(request.email(), id); profile.setEmail(request.email().trim()); }
        if (request.bio() != null) { requireText(request.bio(), "bio"); profile.setBio(request.bio()); }
        if (request.subjectTags() != null) { requireTags(request.subjectTags(), "subjectTags"); profile.setSubjectTags(List.copyOf(request.subjectTags())); }
        return toResponse(repository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<TutorProfileResponse> searchByTag(String tag) {
        if (tag == null || tag.isBlank()) throw badRequest("tag must not be blank");
        return repository.findDistinctByTag(tag).stream().map(this::toResponse).toList();
    }

    private TutorProfile requireProfile(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor profile not found"));
    }
    private void ensureEmailAvailable(String email, Long id) {
        repository.findByEmailIgnoreCase(email.trim()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already exists");
        });
    }
    private void requireText(String value, String field) { if (value == null || value.isBlank()) throw badRequest(field + " must not be blank"); }
    private void requireEmail(String email) { requireText(email, "email"); if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) throw badRequest("email must be valid"); }
    private void requireTags(List<String> tags, String field) {
        if (tags == null || tags.stream().anyMatch(t -> t == null || t.isBlank())) throw badRequest(field + " must contain only nonblank tags");
    }
    private ResponseStatusException badRequest(String message) { return new ResponseStatusException(HttpStatus.BAD_REQUEST, message); }
    private TutorProfileResponse toResponse(TutorProfile p) { return new TutorProfileResponse(p.getId(), p.getName(), p.getEmail(), p.getBio(), List.copyOf(p.getSubjectTags())); }
}
