package com.sangramjit.RagApp.user;

import com.sangramjit.RagApp.user.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.webmvc.autoconfigure.WebMvcProperties;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User getUserById(UUID id) throws Exception {
        return userRepository.findById(id).orElseThrow(
                ()->new Exception("No user found with id"+id)
        );

    }

    public UserResponse getResponse(UUID id) throws Exception {
        User user=getUserById(id);
        return UserResponse.getResponse(user);
    }
}
