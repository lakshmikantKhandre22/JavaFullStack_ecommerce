package com.ecommerce_backend.service;

import com.ecommerce_backend.dto.AddressRequest;
import com.ecommerce_backend.dto.AddressResponse;
import com.ecommerce_backend.entity.Address;
import com.ecommerce_backend.entity.User;
import com.ecommerce_backend.exception.ResourceNotFoundException;
import com.ecommerce_backend.repository.AddressRepository;
import com.ecommerce_backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressService(AddressRepository addressRepository,
                          UserRepository userRepository) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public AddressResponse addAddress(String email, AddressRequest request) {
        User user = findUser(email);

        if (request.defaultAddress()) {
            clearDefaults(user.getId(), request.addressType());
        }

        Address address = new Address(
                user,
                request.fullName().trim(),
                request.phone().trim(),
                request.addressLine1().trim(),
                request.addressLine2() == null ? null : request.addressLine2().trim(),
                request.city().trim(),
                request.state().trim(),
                request.postalCode().trim(),
                request.country().trim(),
                request.addressType(),
                request.defaultAddress()
        );

        return toResponse(addressRepository.save(address));
    }

    @Transactional
    public AddressResponse updateAddress(String email, Long addressId, AddressRequest request) {
        User user = findUser(email);
        Address address = findOwnedAddress(addressId, user.getId());

        if (request.defaultAddress()) {
            clearDefaults(user.getId(), request.addressType());
        }

        address.update(
                request.fullName().trim(),
                request.phone().trim(),
                request.addressLine1().trim(),
                request.addressLine2() == null ? null : request.addressLine2().trim(),
                request.city().trim(),
                request.state().trim(),
                request.postalCode().trim(),
                request.country().trim(),
                request.addressType(),
                request.defaultAddress()
        );

        return toResponse(addressRepository.save(address));
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> getAddresses(String email) {
        User user = findUser(email);
        return addressRepository.findByUserIdOrderByIdDesc(user.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AddressResponse getAddress(String email, Long addressId) {
        User user = findUser(email);
        return toResponse(findOwnedAddress(addressId, user.getId()));
    }

    @Transactional
    public void deleteAddress(String email, Long addressId) {
        User user = findUser(email);
        Address address = findOwnedAddress(addressId, user.getId());
        addressRepository.delete(address);
    }

    @Transactional
    public AddressResponse setDefaultAddress(String email, Long addressId) {
        User user = findUser(email);
        Address address = findOwnedAddress(addressId, user.getId());

        clearDefaults(user.getId(), address.getAddressType());
        address.setDefaultAddress(true);

        return toResponse(addressRepository.save(address));
    }

    private void clearDefaults(Long userId, com.ecommerce_backend.enums.AddressType addressType) {
        addressRepository.findByUserIdAndAddressType(userId, addressType)
                .forEach(address -> address.setDefaultAddress(false));
    }

    private Address findOwnedAddress(Long addressId, Long userId) {
        return addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found for this customer."));
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated customer not found."));
    }

    private AddressResponse toResponse(Address address) {
        return new AddressResponse(
                address.getId(),
                address.getFullName(),
                address.getPhone(),
                address.getAddressLine1(),
                address.getAddressLine2(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getCountry(),
                address.getAddressType(),
                address.isDefaultAddress()
        );
    }
}
