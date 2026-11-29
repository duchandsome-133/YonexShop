package com.yonex.shop.service;

import com.yonex.shop.entity.Cart;
import com.yonex.shop.entity.CartItem;
import com.yonex.shop.entity.ProductVariant;
import com.yonex.shop.entity.User;
import com.yonex.shop.repository.CartItemRepository;
import com.yonex.shop.repository.CartRepository;
import com.yonex.shop.repository.ProductVariantRepository;
import com.yonex.shop.repository.UserRepository;
import com.yonex.shop.service.impl.CartServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;
    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private ProductVariantRepository productVariantRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CartServiceImpl cartService;

    private Cart cart;
    private CartItem item1;
    private CartItem item2;

    @BeforeEach
    void setUp() {
        User user = User.builder().userId(1L).email("customer@yonexshop.vn").build();
        cart = Cart.builder().cartId(10L).user(user).items(new ArrayList<>()).build();
        item1 = CartItem.builder().cartItemId(101L).cart(cart).variant(ProductVariant.builder().variantId(1L).build()).quantity(1).build();
        item2 = CartItem.builder().cartItemId(102L).cart(cart).variant(ProductVariant.builder().variantId(2L).build()).quantity(2).build();
        cart.getItems().add(item1);
        cart.getItems().add(item2);
    }

    @Test
    @DisplayName("Xóa 1 sản phẩm khỏi giỏ: Xóa khỏi collection quản lý và gọi delete")
    void testRemoveCartItem_RemovesFromCollectionAndDeletes() {
        when(cartRepository.findByUser_UserId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findById(101L)).thenReturn(Optional.of(item1));

        cartService.removeCartItem(1L, 101L);

        assertEquals(1, cart.getItems().size());
        assertEquals(102L, cart.getItems().get(0).getCartItemId());
        verify(cartItemRepository, times(1)).delete(item1);
    }

    @Test
    @DisplayName("Xóa toàn bộ giỏ hàng: Làm rỗng collection quản lý và gọi deleteByCart")
    void testClearCart_ClearsCollectionAndDeletesByCart() {
        when(cartRepository.findByUser_UserId(1L)).thenReturn(Optional.of(cart));

        cartService.clearCart(1L);

        assertTrue(cart.getItems().isEmpty());
        verify(cartItemRepository, times(1)).deleteByCart(cart);
    }
}
