package com.example.networktrading.repositories;

import com.example.networktrading.models.Order;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends CrudRepository<Order, Long> {
    // SELECT * -
    @Query("SELECT * FROM orders WHERE user_id = :userId")
    List<Order> findByUserId(@Param("userId") Long userId);


    @Query("SELECT * FROM orders WHERE product_id = :productId")
    List<Order> findByProductId(@Param("productId") Long productId);

}