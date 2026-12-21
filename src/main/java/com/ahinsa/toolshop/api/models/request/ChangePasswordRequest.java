package com.ahinsa.toolshop.api.models.request;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Body of POST /users/change-password, as defined in the OpenAPI spec. */
public record ChangePasswordRequest(
        @JsonProperty("current_password") String currentPassword,
        @JsonProperty("new_password") String newPassword,
        @JsonProperty("new_password_confirmation") String newPasswordConfirmation) {
}
