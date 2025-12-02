package com.user.auth.auth_api.repository;

import com.user.auth.auth_api.entity.Address;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AddressRepository extends JpaRepository<Address, Long> {
}
