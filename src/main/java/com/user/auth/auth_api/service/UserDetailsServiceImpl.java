package com.user.auth.auth_api.service;

import com.user.auth.auth_api.dto.User.UserRequestDTO;
import com.user.auth.auth_api.dto.User.UserResponseDTO;
import com.user.auth.auth_api.dto.User.UserUpdateDTO;
import com.user.auth.auth_api.entity.User;
import com.user.auth.auth_api.mapper.UserMapper;
import com.user.auth.auth_api.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


import java.util.List;

import java.util.stream.Collectors;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private PasswordEncoder passwordEncoder;

        @Override
        public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

                User user = userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new UsernameNotFoundException("User not found with email: " + email)
                        );

                List<GrantedAuthority> authorities = user.getRoles().stream()
                        .map(role -> new SimpleGrantedAuthority(role.getName()))
                        .collect(Collectors.toList());


                return org.springframework.security.core.userdetails.User.builder()
                        .username(user.getEmail())
                        .password(user.getPassword())
                        .authorities(authorities)
                        .accountLocked(false)
                        .disabled(false)
                        .build();
        }


        //create User

        public UserResponseDTO createUser(UserRequestDTO dto){

                if(dto == null) return  null;

                // Check if email already exists
                if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
                        throw new RuntimeException("Email is already taken");
                }

                // Check if username already exists
                if (userRepository.findByUsername(dto.getUsername()).isPresent()) {
                        throw new RuntimeException("Username is already taken");
                }

                User user = UserMapper.toEntity(dto);
                User saved = userRepository.save(user);
                return  UserMapper.toResponseDTO(saved);
        }

        // Get User by Id
        public UserResponseDTO getUser(Long id) {
                User user = userRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("User not found"));
                return UserMapper.toResponseDTO(user);
        }

        // Get All Users
        public List<UserResponseDTO> getAllUsers() {
                return userRepository.findAll().stream().map(UserMapper::toResponseDTO).collect(Collectors.toList());
        }

        // Update User
        /**
         * Update a user
         */
        public UserResponseDTO updateUser(Long id, UserUpdateDTO updateDTO) {
                User existingUser = userRepository.findById(id)
                        .orElseThrow(() -> new RuntimeException("User not found with id " + id));

                // Map Update DTO to existing entity
                User updatedUser = UserMapper.toEntity(updateDTO, existingUser);

                User savedUser = userRepository.save(updatedUser);
                return UserMapper.toResponseDTO(savedUser);
        }

        // Delete User
        public void deleteUser(Long id) {
                userRepository.deleteById(id);
        }

}



