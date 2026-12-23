package com.rentnow.api.dto;

import com.rentnow.api.model.User;
import jakarta.validation.constraints.*;
import java.util.UUID;

public final class AuthDtos {
    /** El registro público crea siempre una cuenta de jugador. */
    public record Register(@NotBlank @Email String email, @NotBlank @Size(min = 8, max = 72) String password,
                           @NotBlank String firstName, @NotBlank String lastName, @NotBlank String phone) {}
    public record Login(@NotBlank String email, @NotBlank String password) {}
    public record Forgot(@NotBlank @Email String email) {}
    public record Reset(@NotBlank String token, @NotBlank @Size(min = 8, max = 72) String password) {}
    public record UserResponse(UUID id, String email, String firstName, String lastName, String role, String phone,
                               String province, String city, String address, String birthDate, boolean enabled) {
        public static UserResponse of(User u) {
            return new UserResponse(u.id, u.email, u.firstName, u.lastName, u.role, u.phone, u.province, u.city,
                    u.address, u.birthDate, u.enabled);
        }
    }
    public record Session(String token, UserResponse user) {}

    public record AdminUser(@NotBlank @Email String email, @NotBlank String firstName, @NotBlank String lastName,
                            @NotNull @Pattern(regexp = "CLIENT|OWNER|ADMIN") String role, String phone,
                            String province, String city, String address, String birthDate) {}
    public record Enabled(@NotNull Boolean enabled) {}
}
