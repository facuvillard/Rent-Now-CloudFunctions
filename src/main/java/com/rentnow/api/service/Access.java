package com.rentnow.api.service;

import com.rentnow.api.error.ApiException;
import com.rentnow.api.model.Complex;
import com.rentnow.api.repository.ComplexRepository;
import com.rentnow.api.security.AuthUser;
import org.springframework.stereotype.Component;
import java.util.UUID;

/** Chequeos de propiedad. Un ADMIN puede operar sobre cualquier complejo. */
@Component
public class Access {
    private final ComplexRepository complexes;

    Access(ComplexRepository complexes) { this.complexes = complexes; }

    public Complex complex(UUID id) {
        return complexes.findById(id).filter(c -> c.deletedAt == null).orElseThrow(() -> ApiException.notFound("El complejo"));
    }

    public boolean manages(AuthUser user, Complex complex) {
        return user != null && (user.isAdmin() || complex.isOwnedBy(user.id()));
    }

    public Complex managed(AuthUser user, UUID complexId) {
        Complex complex = complex(complexId);
        if (!manages(user, complex)) throw ApiException.forbidden();
        return complex;
    }
}
