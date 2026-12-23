package com.rentnow.api.dto;

import com.rentnow.api.model.User;
import jakarta.validation.constraints.*;
import java.util.UUID;

public final class AuthDtos {
    public record Register(@NotBlank @Email String email, @NotBlank @Size(min = 8, max = 72) String password,
                           @NotBlank String firstName, @NotBlank String lastName, @Pattern(regexp = "CLIENT|OWNER") String role,
                           String phone, String province, String city, String address, String birthDate) {}
    public record Login(@NotBlank String email, @NotBlank String password) {}
    public record Google(@NotBlank String idToken) {}
    public record Forgot(@NotBlank @Email String email) {}
    public record Reset(@NotBlank String token, @NotBlank @Size(min = 8, max = 72) String password) {}
    public record ProfileUpdate(@Size(min = 1) String firstName, @Size(min = 1) String lastName, String phone,
                                String province, String city, String address, String birthDate) {}

    public record UserResponse(UUID id, String email, String firstName, String lastName, String role, String phone,
                               String province, String city, String address, String birthDate, boolean enabled,
                               boolean profileComplete) {
        public static UserResponse of(User u) {
            boolean complete = u.phone != null && !u.phone.isBlank() && u.province != null && u.city != null;
            return new UserResponse(u.id, u.email, u.firstName, u.lastName, u.role, u.phone, u.province, u.city,
                    u.address, u.birthDate, u.enabled, complete);
        }
    }
    public record Session(String token, UserResponse user) {}

    public record AdminUser(@NotBlank @Email String email, @NotBlank String firstName, @NotBlank String lastName,
                            @NotNull @Pattern(regexp = "CLIENT|OWNER|ADMIN") String role, String phone,
                            String province, String city, String address, String birthDate) {}
    public record Enabled(@NotNull Boolean enabled) {}
}
