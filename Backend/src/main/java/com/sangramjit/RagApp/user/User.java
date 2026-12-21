package com.sangramjit.RagApp.user;

import com.sangramjit.RagApp.common.AuditableEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.webmvc.autoconfigure.WebMvcProperties;
@Getter
@Setter
@Entity
@Table(name = "users")
public class User extends AuditableEntity {

    @Column(nullable = false,unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role=Role.USER;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status=Status.ACTIVE;

    @Column(nullable = false)
    private boolean emailVerified=false;

    public static User register(String email,String password,String fullName){
        User user=new User();
        user.setEmail(email);
        user.setPassword(password);
        user.setFullName(fullName);

        return user;
    }
}
