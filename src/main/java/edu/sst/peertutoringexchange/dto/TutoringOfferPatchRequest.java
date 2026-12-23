package edu.sst.peertutoringexchange.dto;

import java.util.List;

public record TutoringOfferPatchRequest(
        String title,
        String description,
        List<String> topicTags,
        Long ownerId) {}
