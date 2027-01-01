package com.shopsphere.address.repository;

import com.shopsphere.address.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findByUser_IdOrderByDefaultAddressDescCreatedAtDesc(
            Long userId
    );

    Optional<Address> findByIdAndUser_Id(
            Long addressId,
            Long userId
    );

    long countByUser_Id(Long userId);

    Optional<Address> findByUser_IdAndDefaultAddressTrue(
            Long userId
    );
}
