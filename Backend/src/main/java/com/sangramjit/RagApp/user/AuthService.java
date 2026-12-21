package com.sangramjit.RagApp.user;

import com.sangramjit.RagApp.common.ApiException;
import com.sangramjit.RagApp.common.ErrorCode;
import com.sangramjit.RagApp.security.JwtService;
import com.sangramjit.RagApp.user.dto.LoginRequest;
import com.sangramjit.RagApp.user.dto.RegisterRequest;
import com.sangramjit.RagApp.user.dto.UserResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.webmvc.autoconfigure.WebMvcProperties;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@Transactional
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    public AuthResponse register(RegisterRequest request) throws Exception {
        String email=request.email().trim().toLowerCase();
        //duplicate registration
        if(userRepository.existsByEmail(email)){
            throw new Exception("An email already exists");
        }
        //if password is in common list
        if(CommonPasswords.LIST.contains(request.password().toLowerCase())){
            throw new Exception("The password is not accepted");
        }
        User user=User.register(request.email(),
                passwordEncoder.encode(request.password()),request.fullName());
        user=userRepository.save(user);
        return authResponse(user);
    }

    public AuthResponse login(LoginRequest loginRequest)throws Exception{
        String email=loginRequest.email().trim().toLowerCase();
        User user=userRepository.findByEmail(email)
                .orElseThrow(()->new BadCredentialsException("Invalid email or password"));
        if(!passwordEncoder.matches(loginRequest.password(),user.getPassword()))
            throw new BadCredentialsException("Invalid email or password");
        if(user.getStatus()==Status.SUSPEND){
            throw new  ApiException(ErrorCode.FORBIDDEN,"This account has been suspended");
        }
        return issueAccessToken(user);

    }
    private AuthResponse authResponse(User user){
        return new AuthResponse(
                "dummyToken",
                UserResponse.getResponse(user)
        );
    }
    private AuthResponse issueAccessToken(User user) {
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail(), user.getRole().name());
        System.out.println("JWT USER ID: " + user.getId());
        return new AuthResponse(accessToken, UserResponse.getResponse(user));
    }
}
