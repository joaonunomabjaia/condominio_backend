package com.tres_m.entity;

import com.tres_m.enums.UserPlatform;
import io.micronaut.serde.annotation.Serdeable;
import jakarta.persistence.*;
import lombok.*;

import java.util.Date;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@AllArgsConstructor
@Serdeable
public class User extends Person {

    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(length = 50)
    private String status;

    @Column(name = "should_reset_password")
    private Boolean shouldResetPassword = false;

    @Column(length = 255)
    private String salt;

    @Enumerated(EnumType.STRING)
    @Column(name = "platform", nullable = false, length = 20)
    private UserPlatform platform = UserPlatform.BOTH;

    // 🔹 NOVOS CAMPOS PARA OTP
    @Column(name = "otp_code", length = 6)
    private String otpCode;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "otp_expiry")
    private Date otpExpiry;

    public User() {

    }

    public List<UserRole> getUserGroupRoles() {
        return null;
    }

    @Override
    public String toString() {
        return "User{" +
                "username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", password='" + password + '\'' +
                ", status='" + status + '\'' +
                ", shouldResetPassword=" + shouldResetPassword +
                ", salt='" + salt + '\'' +
                ", platform=" + platform +
                ", otpCode='" + otpCode + '\'' +
                ", otpExpiry=" + otpExpiry +
                '}';
    }
}

