package com.user.auth.auth_api.dto.User;

import com.user.auth.auth_api.dto.Address.AddressRequestDTO;
import com.user.auth.auth_api.dto.Role.RoleRequestDTO;
import com.user.auth.auth_api.entity.Address;
import com.user.auth.auth_api.entity.Role;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Set;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRequestDTO {

    private String firstname;
    private String lastname;
    private String email;
    private String username;
    private String password;
    private String gender;
    private Set<RoleRequestDTO> roles;
    private List<AddressRequestDTO> addresses;
}
