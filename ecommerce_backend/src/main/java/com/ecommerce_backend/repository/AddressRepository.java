package com.ecommerce_backend.repository;

import com.ecommerce_backend.entity.Address;
import com.ecommerce_backend.enums.AddressType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByUserIdOrderByIdDesc(Long userId);
    Optional<Address> findByIdAndUserId(Long addressId, Long userId);
    List<Address> findByUserIdAndAddressType(Long userId, AddressType addressType);
}
