package edu.sst.peertutoringexchange.dto;

import jakarta.validation.constraints.Email;
import java.util.List;

public record TutorProfilePatchRequest(
        String name,
        @Email String email,
        String bio,
        List<String> subjectTags) {}
