package edu.sst.peertutoringexchange.controller;

import edu.sst.peertutoringexchange.dto.*;
import edu.sst.peertutoringexchange.service.TutoringOfferService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class TutoringOfferController {
    private final TutoringOfferService service;

    public TutoringOfferController(TutoringOfferService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<TutoringOfferResponse> create(@Valid @RequestBody TutoringOfferCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public List<TutoringOfferResponse> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public TutoringOfferResponse findById(@PathVariable Long id) { return service.findById(id); }

    @PutMapping("/{id}")
    public TutoringOfferResponse replace(@PathVariable Long id, @Valid @RequestBody TutoringOfferReplaceRequest request) { return service.replace(id, request); }

    @PatchMapping("/{id}")
    public TutoringOfferResponse patch(@PathVariable Long id, @RequestBody TutoringOfferPatchRequest request) { return service.patch(id, request); }

    @GetMapping("/search")
    public List<TutoringOfferResponse> searchByTag(@RequestParam String tag) { return service.searchByTag(tag); }

    @GetMapping("/by-owner/{ownerId}")
    public List<TutoringOfferResponse> findByOwnerId(@PathVariable Long ownerId) { return service.findByOwnerId(ownerId); }
}
