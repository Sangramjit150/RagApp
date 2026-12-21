package com.sangramjit.RagApp.user;

import com.sangramjit.RagApp.common.ApiResponse;
import com.sangramjit.RagApp.security.CurrentUser;
import com.sangramjit.RagApp.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    @GetMapping("/me/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getDetails(@PathVariable UUID id)throws
            Exception{
        return ResponseEntity.ok(ApiResponse.ok(userService.getResponse(id)));
    }
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<UserResponse>>getInfo(@CurrentUser UUID id)
            throws Exception{
        return ResponseEntity.ok(ApiResponse.ok(userService.getResponse(id)));
    }
}
