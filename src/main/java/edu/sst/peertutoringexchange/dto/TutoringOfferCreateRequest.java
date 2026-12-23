package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record TutoringOfferCreateRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotNull List<@NotBlank String> topicTags,
        @NotNull Long ownerId) {}
