package com.sangramjit.RagApp.user;

import com.sangramjit.RagApp.common.ApiResponse;
import com.sangramjit.RagApp.user.dto.LoginRequest;
import com.sangramjit.RagApp.user.dto.RegisterRequest;
import com.sangramjit.RagApp.user.dto.UserResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>>register(
            @Valid @RequestBody RegisterRequest request
            ) throws Exception {
        return ResponseEntity.ok(
                ApiResponse.ok(authService.register(request))
        );
    }
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>>login(@Valid @RequestBody LoginRequest
                                                          loginRequest)throws Exception{
        return ResponseEntity.ok(ApiResponse.ok(authService.login(loginRequest)));
    }


}
