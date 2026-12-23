package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.service.TutorProfileService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/profiles")
public class TutorProfileController {
    private final TutorProfileService service;

    public TutorProfileController(TutorProfileService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<TutorProfileResponse> create(@Valid @RequestBody TutorProfileCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public List<TutorProfileResponse> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public TutorProfileResponse findById(@PathVariable Long id) { return service.findById(id); }

    @PutMapping("/{id}")
    public TutorProfileResponse replace(@PathVariable Long id, @Valid @RequestBody TutorProfileReplaceRequest request) { return service.replace(id, request); }

    @PatchMapping("/{id}")
    public TutorProfileResponse patch(@PathVariable Long id, @RequestBody TutorProfilePatchRequest request) { return service.patch(id, request); }

    @GetMapping("/search")
    public List<TutorProfileResponse> searchByTag(@RequestParam String tag) { return service.searchByTag(tag); }
}
