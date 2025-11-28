package com.example.networktrading.repositories;

import com.example.networktrading.models.Order;
import com.example.networktrading.models.User;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends CrudRepository<User, Long> {

    @Query("SELECT * FROM orders WHERE user_id = :userId")
    List<Order> findByUserId(@Param("userId") Long userId);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    Optional<User> findByEmail(@Param("email") String email);
}