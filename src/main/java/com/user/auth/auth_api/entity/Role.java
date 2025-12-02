package com.user.auth.auth_api.entity;


import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Table(name = "role_table")
@Setter @Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    /*
     * Bidirectional ManyToMany back to User.
     * mappedBy must match the field name in User: private Set<Role> roles;
     * Exclude from Lombok-generated toString / equals/hashCode to avoid recursion.
     */
    @ManyToMany(mappedBy = "roles", fetch = FetchType.LAZY)
    private Set<User> users;
}
