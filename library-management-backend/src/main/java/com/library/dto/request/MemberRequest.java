package com.library.dto.request;

import com.library.entity.MemberStatus;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class MemberRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name must not exceed 255 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @Size(max = 20, message = "Phone must not exceed 20 characters")
    private String phone;

    private MemberStatus status = MemberStatus.ACTIVE;
}
