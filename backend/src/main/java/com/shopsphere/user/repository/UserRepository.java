
package com.shopsphere.user.repository;

import com.shopsphere.user.entity.User;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("""
        SELECT COUNT(DISTINCT u.id)
        FROM User u
        JOIN u.roles r
        WHERE r.name = 'ROLE_CUSTOMER'
        """)
    long countCustomers();

//    @Query("""
//        SELECT DISTINCT u
//        FROM User u
//        JOIN u.roles r
//        WHERE r.name = 'ROLE_CUSTOMER'
//        ORDER BY u.id DESC
//        """)
//    Page<User> findAllCustomers(Pageable pageable);



    @Query("""
    SELECT DISTINCT u
    FROM User u
    JOIN u.roles r
    WHERE r.name = 'ROLE_CUSTOMER'
    ORDER BY u.id DESC
    """)
    Page<User> findAllCustomers(Pageable pageable);


    @Query("""
    SELECT DISTINCT u
    FROM User u
    JOIN u.roles r
    WHERE r.name = 'ROLE_CUSTOMER'
    AND (
        LOWER(u.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
        OR u.phoneNumber LIKE CONCAT('%', :keyword, '%')
    )
    ORDER BY u.id DESC
    """)
    Page<User> searchCustomers(
            @Param("keyword") String keyword,
            Pageable pageable
    );


    @Query("""
        SELECT DISTINCT u
        FROM User u
        JOIN u.roles r
        WHERE r.name = 'ROLE_CUSTOMER'
        AND u.id = :customerId
        """)
    Optional<User> findCustomerById(
            @Param("customerId") Long customerId
    );
}
