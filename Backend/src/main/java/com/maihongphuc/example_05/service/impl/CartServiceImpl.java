package com.maihongphuc.example_05.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import com.maihongphuc.example_05.entity.Cart;
import com.maihongphuc.example_05.entity.CartItem;
import com.maihongphuc.example_05.entity.Product;
import com.maihongphuc.example_05.entity.User;
import com.maihongphuc.example_05.exceptions.APIException;
import com.maihongphuc.example_05.exceptions.ResourceNotFoundException;
import com.maihongphuc.example_05.payloads.AddressDTO;
import com.maihongphuc.example_05.payloads.CartDTO;
import com.maihongphuc.example_05.payloads.CartItemDTO;
import com.maihongphuc.example_05.payloads.CategoryDTO;
import com.maihongphuc.example_05.payloads.ProductDTO;
import com.maihongphuc.example_05.payloads.UserDTO;
import com.maihongphuc.example_05.repository.CartItemRepo;
import com.maihongphuc.example_05.repository.CartRepo;
import com.maihongphuc.example_05.repository.ProductRepo;
import com.maihongphuc.example_05.repository.UserRepo;
import com.maihongphuc.example_05.service.CartService;

@Service
@Transactional
public class CartServiceImpl implements CartService {

    @Autowired
    private CartRepo cartRepo;

    @Autowired
    private ProductRepo productRepo;

    @Autowired
    private CartItemRepo cartItemRepo;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public CartDTO addProductToCart(Long cartId, Long productId, Integer quantity) {
        Cart cart = cartRepo.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));

        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        // Kiểm tra xem sản phẩm đã có trong giỏ hàng chưa
        Optional<CartItem> existingCartItem = cartItemRepo.findByCartIdAndProductId(cartId, productId);

        if (existingCartItem.isPresent()) {
            throw new APIException("Product " + product.getProductName() + " already exists in the cart!");
        }

        if (product.getQuantity() == 0) {
            throw new APIException("Product " + product.getProductName() + " is not available!");
        }
        if (product.getQuantity() < quantity) {
            throw new APIException("Product " + product.getProductName() + " has less than the requested quantity!");
        }

        // Tạo cart item mới
        CartItem newCartItem = new CartItem();
        newCartItem.setProduct(product);
        newCartItem.setCart(cart);
        newCartItem.setQuantity(quantity);
        
        // Tính toán giá - nếu specialPrice > 0 dùng specialPrice, ngược lại dùng productPrice
        double specialPrice = (product.getSpecialPrice() > 0.0) ? 
                product.getSpecialPrice() : product.getProductPrice();
        newCartItem.setTotalPrice(specialPrice * quantity);
        
        cartItemRepo.save(newCartItem);

        // Cập nhật số lượng sản phẩm
        product.setQuantity(product.getQuantity() - quantity);
        productRepo.save(product);

        // Cập nhật tổng giá giỏ hàng
        cart.calculateTotalPrice();
        cartRepo.save(cart);

        return mapCartToDTO(cart);
    }

    @Override
    public List<CartDTO> getAllCarts() {
        List<Cart> carts = cartRepo.findAll();
        if (carts.isEmpty()) {
            throw new APIException("No cart exists!");
        }

        return carts.stream()
                .map(this::mapCartToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CartDTO getCart(String emailId) {
        User user = userRepo.findByEmail(emailId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", emailId));
        
        Cart cart = cartRepo.findByUserUserId(user.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "user_id", user.getUserId()));
        
        return mapCartToDTO(cart);
    }

    @SuppressWarnings("unused")
    @Override
    public CartDTO updateProductFromCart(Long cartId, Long productId) {
        Cart cart = cartRepo.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));
        
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        CartItem cartItem = cartItemRepo.findByCartIdAndProductId(cartId, productId)
                .orElseThrow(() -> new APIException("Product not found in cart!"));

        cartItemRepo.save(cartItem);
        return mapCartToDTO(cart);
    }

    @Override
    public CartDTO updateProductQuantityInCart(Long cartId, Long productId, Integer quantity) {
        Cart cart = cartRepo.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));
        
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        if (product.getQuantity() == 0) {
            throw new APIException("Product " + product.getProductName() + " is not available!");
        }

        CartItem cartItem = cartItemRepo.findByCartIdAndProductId(cartId, productId)
                .orElseThrow(() -> new APIException("Product " + product.getProductName() + " not found in cart!"));

        // Tính toán sự thay đổi số lượng
        int quantityDifference = quantity - cartItem.getQuantity();
        
        if (product.getQuantity() < quantityDifference) {
            throw new APIException("Product " + product.getProductName() + " has less than requested quantity!");
        }

        // Cập nhật số lượng
        cartItem.setQuantity(quantity);
        
        // Tính toán giá - nếu specialPrice > 0 dùng specialPrice, ngược lại dùng productPrice
        double specialPrice = (product.getSpecialPrice() > 0.0) ? 
                product.getSpecialPrice() : product.getProductPrice();
        double totalItemPrice = specialPrice * quantity;
        cartItem.setTotalPrice(totalItemPrice);
        
        cartItemRepo.save(cartItem);

        // Cập nhật số lượng sản phẩm
        product.setQuantity(product.getQuantity() - quantityDifference);
        productRepo.save(product);

        // Cập nhật tổng giá giỏ hàng
        cart.calculateTotalPrice();
        cartRepo.save(cart);

        return mapCartToDTO(cart);
    }

    @Override
    public String deleteProductFromCart(Long cartId, Long productId) {
        Cart cart = cartRepo.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));

        CartItem cartItem = cartItemRepo.findByCartIdAndProductId(cartId, productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "productId", productId));

        Product product = cartItem.getProduct();
        
        // Trả lại số lượng sản phẩm vào kho
        product.setQuantity(product.getQuantity() + cartItem.getQuantity());
        productRepo.save(product);

        // Xóa cart item
        cartItemRepo.delete(cartItem);

        // Cập nhật tổng giá giỏ hàng
        cart.calculateTotalPrice();
        cartRepo.save(cart);

        return "Product " + product.getProductName() + " removed from the cart!";
    }

    // CÁC PHƯƠNG THỨC MỚI - THÊM VÀO
    @Override
    public CartDTO getCartByUserEmail(String email) {
        return getCart(email); // Sử dụng phương thức hiện có
    }

    @Override
    public CartDTO getCartByUserId(Long userId) {
        Cart cart = cartRepo.findByUserUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "user_id", userId));
        return mapCartToDTO(cart);
    }

    @Override
    public CartDTO updateProductQuantity(Long cartId, Long productId, Integer quantity) {
        return updateProductQuantityInCart(cartId, productId, quantity); // Sử dụng phương thức hiện có
    }

    @Override
    public String removeProductFromCart(Long cartId, Long productId) {
        return deleteProductFromCart(cartId, productId); // Sử dụng phương thức hiện có
    }

    @Override
    public String clearCart(Long cartId) {
        Cart cart = cartRepo.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));

        // Trả lại tất cả sản phẩm vào kho
        cart.getCartItems().forEach(cartItem -> {
            Product product = cartItem.getProduct();
            product.setQuantity(product.getQuantity() + cartItem.getQuantity());
            productRepo.save(product);
        });

        // Xóa tất cả cart items
        cart.getCartItems().clear();
        cart.setTotalPrice(0.0);
        cartRepo.save(cart);

        return "Cart cleared successfully";
    }

    @Override
    public CartDTO getCartById(Long cartId) {
        Cart cart = cartRepo.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));
        return mapCartToDTO(cart);
    }

    // Phương thức hỗ trợ để map Cart sang CartDTO
    private CartDTO mapCartToDTO(Cart cart) {
        CartDTO cartDTO = modelMapper.map(cart, CartDTO.class);
        
        // Map cart items to products
        List<ProductDTO> productDTOs = cart.getCartItems().stream()
                .map(cartItem -> modelMapper.map(cartItem.getProduct(), ProductDTO.class))
                .collect(Collectors.toList());
        cartDTO.setProducts(productDTOs);
        
        return cartDTO;
    }
    @Override
public UserDTO getUserByCartId(Long cartId) {
    Cart cart = cartRepo.findById(cartId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));
    
    User user = cart.getUser();
    if (user == null) {
        throw new ResourceNotFoundException("User", "cartId", cartId);
    }
    
    // Map User -> UserDTO
    UserDTO userDTO = modelMapper.map(user, UserDTO.class);
    
    // Thêm thông tin address nếu có
    if (!user.getAddresses().isEmpty()) {
        userDTO.setAddress(modelMapper.map(
            user.getAddresses().get(0), AddressDTO.class));
    }
    
    return userDTO;
}



@Override
public List<CartItemDTO> getCartItemsByCartId(Long cartId) {
    Cart cart = cartRepo.findById(cartId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart", "cartId", cartId));
    
    List<CartItem> cartItems = cart.getCartItems();
    
    if (cartItems.isEmpty()) {
        return new ArrayList<>(); // Trả về list rỗng thay vì throw exception
    }
    
    return cartItems.stream()
            .map(this::mapCartItemToDTO)
            .collect(Collectors.toList());
}

private CartItemDTO mapCartItemToDTO(CartItem cartItem) {
    CartItemDTO cartItemDTO = new CartItemDTO();
    
    // Map basic cart item info
    cartItemDTO.setCartItemId(cartItem.getCartItemId());
    cartItemDTO.setQuantity(cartItem.getQuantity());
    cartItemDTO.setDiscount(cartItem.getDiscount());
    cartItemDTO.setProductPrice(cartItem.getProductPrice());
    cartItemDTO.setSpecialPrice(cartItem.getSpecialPrice());
    cartItemDTO.setTotalPrice(cartItem.getTotalPrice());
    
    // Map product info
    Product product = cartItem.getProduct();
    if (product != null) {
        cartItemDTO.setProductId(product.getProductId());
        cartItemDTO.setProductName(product.getProductName());
        cartItemDTO.setImage(product.getImage());
        cartItemDTO.setDescription(product.getDescription());
        
        // Map category
        if (product.getCategory() != null) {
            cartItemDTO.setCategoryName(product.getCategory().getCategoryName());
        }
        
        // Map full product DTO
        ProductDTO productDTO = modelMapper.map(product, ProductDTO.class);
        cartItemDTO.setProduct(productDTO);
    }
    
    return cartItemDTO;
}



}