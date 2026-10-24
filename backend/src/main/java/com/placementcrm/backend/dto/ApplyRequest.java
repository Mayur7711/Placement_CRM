package com.placementcrm.backend.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class ApplyRequest {

    @Size(max = 2000, message = "Cover note is too long")
    private String coverNote;
}