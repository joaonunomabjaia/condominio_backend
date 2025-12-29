package com.tres_m.dto;

import com.tres_m.base.BaseEntity;
import com.tres_m.entity.User;
import com.tres_m.enums.UserPlatform;
import io.micronaut.core.annotation.Introspected;
import io.micronaut.serde.annotation.Serdeable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Introspected
@Serdeable
public class UserDTO extends PersonDTO {

    private String username;
    private String password;
    private String status;
    private String email;
    private String type;
    private String phone;
    private String alternativePhone;

    private Boolean shouldResetPassword;
    private String salt;

    private String platform; // Novo campo alinhado com a entidade

    public UserDTO() {}

    public UserDTO(User user) {
        super(user);
        this.username = user.getUsername();
        this.password = user.getPassword();
        this.status = user.getStatus();
        this.email = user.getEmail();
        this.phone = user.getPhone();
        this.alternativePhone = user.getAlternativePhone();
        this.shouldResetPassword = user.getShouldResetPassword();
        this.salt = user.getSalt();
        this.platform = user.getPlatform().name(); // Mapear o campo platform
    }

    @Override public BaseEntity toEntity() { return null; }

//    @Override
//    public BaseEntity toEntity() {
//        User user = new User();
//        super.toEntity(user); // Assuming PersonDTO has a method to map fields
//        user.setUsername(this.username);
//        user.setPassword(this.password);
//        user.setStatus(this.status);
//        user.setEmail(this.email);
//        user.setPhone(this.phone);
//        user.setAlternativePhone(this.alternativePhone);
//        user.setShouldResetPassword(this.shouldResetPassword);
//        user.setSalt(this.salt);
//        user.setPlatform(this.platform); // Mapear platform de volta
//        return user;
//    }
}
