package com.betting.settlement.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
public class EventOutcomeRequest {

    @NotBlank(message = "eventId is required")
    private String eventId;

    private String eventName;

    @NotBlank(message = "eventWinnerId is required")
    private String eventWinnerId;
}

