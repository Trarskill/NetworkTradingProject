package com.example.networktrading.services;

import com.example.networktrading.models.Product;
import com.example.networktrading.repositories.OrderRepository;
import com.example.networktrading.repositories.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void testCreateThenDeleteProduct() {
        Long productId = 55L;
        Product product = new Product();
        product.setId(productId);
        product.setName("Temporary Item");
        product.setPrice(99.99);

        lenient().when(orderRepository.findByProductId(productId)).thenReturn(Collections.emptyList());

        productService.saveProduct(product);
        productService.deleteProduct(productId);

        InOrder inOrder = inOrder(productRepository);

        inOrder.verify(productRepository).save(product);
        inOrder.verify(productRepository).deleteById(productId);
    }
}