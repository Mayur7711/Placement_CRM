package com.placementcrm.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class RejectRequest {

    @NotBlank(message = "Rejection remark is required")
    private String remark;
}