package com.sangramjit.RagApp.security;

import java.util.UUID;

public record AuthPrincipal
        (UUID userId,String email,String role) {

}
