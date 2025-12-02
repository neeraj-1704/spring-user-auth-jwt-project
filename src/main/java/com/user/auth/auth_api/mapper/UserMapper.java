package com.user.auth.auth_api.mapper;

import com.user.auth.auth_api.dto.Address.AddressRequestDTO;
import com.user.auth.auth_api.dto.Address.AddressResponseDTO;
import com.user.auth.auth_api.dto.Role.RoleRequestDTO;
import com.user.auth.auth_api.dto.Role.RoleResponseDTO;
import com.user.auth.auth_api.dto.User.UserRequestDTO;
import com.user.auth.auth_api.dto.User.UserResponseDTO;
import com.user.auth.auth_api.dto.User.UserUpdateDTO;
import com.user.auth.auth_api.entity.Address;
import com.user.auth.auth_api.entity.Role;
import com.user.auth.auth_api.entity.User;

import java.util.*;
import java.util.stream.Collectors;

public class UserMapper {

    private UserMapper() { /* utility */ }

    /**
     * Map create request DTO -> User entity
     */
    public static User toEntity(UserRequestDTO dto) {
        if (dto == null) return null;

        // build basic user without addresses (we will set user on addresses after)
        User user = User.builder()
                .firstname(dto.getFirstname())
                .lastname(dto.getLastname())
                .email(dto.getEmail())
                .username(dto.getUsername())
                .password(dto.getPassword())
                .gender(dto.getGender())
                .build();
        // map roles (if present)
        if (dto.getRoles() != null) {
            Set<Role> roles = dto.getRoles().stream()
                    .filter(Objects::nonNull)
                    .map(UserMapper::roleRequestToRole) // simple Role with name (id if provided should be set by caller)
                    .collect(Collectors.toSet());
            user.setRoles(roles);
        } else {
            user.setRoles(Collections.emptySet());
        }

        // map addresses and set back-reference to user
        if (dto.getAddresses() != null) {
            List<Address> addresses = dto.getAddresses().stream()
                    .filter(Objects::nonNull)
                    .map(ar -> addressRequestToAddress(ar, user))
                    .collect(Collectors.toList());
            user.setAddresses(addresses);
        } else {
            user.setAddresses(Collections.emptyList());
        }

        return user;
    }

    /**
     * Map update DTO -> update existing User entity in-place.
     * Only non-null fields from DTO will overwrite existing values.
     */
    public static User toEntity(UserUpdateDTO dto, User existing) {
        if (dto == null) return existing;

        // Do NOT reassign 'existing'. Instead use a new final reference.
        final User user = (existing != null) ? existing : new User();

        // Basic fields
        if (dto.getFirstname() != null) user.setFirstname(dto.getFirstname());
        if (dto.getLastname() != null) user.setLastname(dto.getLastname());
        if (dto.getEmail() != null) user.setEmail(dto.getEmail());
        if(dto.getUsername() != null) user.setUsername(dto.getUsername());
        if (dto.getPassword() != null) user.setPassword(dto.getPassword());
        if (dto.getGender() != null) user.setGender(dto.getGender());

        // Roles - replace completely if provided
        if (dto.getRoles() != null) {
            Set<Role> roles = dto.getRoles().stream()
                    .filter(Objects::nonNull)
                    .map(UserMapper::roleRequestToRole)
                    .collect(Collectors.toSet());
            user.setRoles(roles);
        }

        // Addresses - replace completely if provided
        if (dto.getAddresses() != null) {
            List<Address> addresses = dto.getAddresses().stream()
                    .filter(Objects::nonNull)
                    .map(ar -> addressRequestToAddress(ar, user))   // user is final
                    .collect(Collectors.toList());
            user.setAddresses(addresses);
        }

        return user;
    }


    /**
     * Map User entity -> UserResponseDTO
     */
    public static UserResponseDTO toResponseDTO(User user) {
        if (user == null) return null;

        Set<RoleResponseDTO> roleDtos = null;
        if (user.getRoles() != null) {
            roleDtos = user.getRoles().stream()
                    .filter(Objects::nonNull)
                    .map(UserMapper::roleToRoleResponse)
                    .collect(Collectors.toSet());
        }

        List<AddressResponseDTO> addressDtos = null;
        if (user.getAddresses() != null) {
            addressDtos = user.getAddresses().stream()
                    .filter(Objects::nonNull)
                    .map(UserMapper::addressToAddressResponse)
                    .collect(Collectors.toList());
        }

        return UserResponseDTO.builder()
                .id(user.getId())
                .firstname(user.getFirstname())
                .lastname(user.getLastname())
                .email(user.getEmail())
                // WARNING: many projects should NOT return password in responses.
                // You kept `password` in your DTO; map it only if you really need to.
                .username(user.getUsername())
                .password(user.getPassword())
                .gender(user.getGender())
                .roles(roleDtos)
                .addresses(addressDtos)
                .build();
    }

    /* ------------------ Helper mappers ------------------ */

    private static Role roleRequestToRole(RoleRequestDTO dto) {
        if (dto == null) return null;
        Role role = new Role();
        role.setName(dto.getName());
        // if your RoleRequestDTO contains id in future, set it here
        return role;
    }

    private static RoleResponseDTO roleToRoleResponse(Role role) {
        if (role == null) return null;
        return RoleResponseDTO.builder()
                .id(role.getId())
                .name(role.getName())
                .build();
    }

    private static Address addressRequestToAddress(AddressRequestDTO dto, User user) {
        if (dto == null) return null;
        Address address = Address.builder()
                .addressLine1(dto.getAddressLine1())
                .addressLine2(dto.getAddressLine2())
                .city(dto.getCity())
                .state(dto.getState())
                .country(dto.getCountry())
                .pincode(dto.getPincode())
                .build();
        // set owning user for bidirectional relation
        address.setUser(user);
        return address;
    }

    private static AddressResponseDTO addressToAddressResponse(Address address) {
        if (address == null) return null;
        return AddressResponseDTO.builder()
                .id(address.getId())
                .addressLine1(address.getAddressLine1())
                .addressLine2(address.getAddressLine2())
                .city(address.getCity())
                .state(address.getState())
                .country(address.getCountry())
                .pincode(address.getPincode())
                .build();
    }
}
