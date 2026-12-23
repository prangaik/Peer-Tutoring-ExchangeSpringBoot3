package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record TutorProfileReplaceRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotBlank String bio,
        @NotNull List<@NotBlank String> subjectTags) {}
