package com.maihongphuc.example_05.service.impl;

import java.util.*;
import java.util.stream.Collectors;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;
import com.maihongphuc.example_05.config.AppConstants;
import com.maihongphuc.example_05.entity.*;
import com.maihongphuc.example_05.exceptions.APIException;
import com.maihongphuc.example_05.exceptions.ResourceNotFoundException;
import com.maihongphuc.example_05.payloads.*;
import com.maihongphuc.example_05.repository.*;
import com.maihongphuc.example_05.service.*;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private RoleRepo roleRepo;

    @Autowired
    private AddressRepo addressRepo;

    // CÓ THỂ XÓA NẾU KHÔNG DÙNG
    // @Autowired
    // private CartService cartService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ModelMapper modelMapper;

    // CÓ THỂ XÓA NẾU KHÔNG DÙNG
    // @Autowired
    // private CartRepo cartRepo;

    // ------------------------------------------------------
    // ✅ REGISTER USER
    // ------------------------------------------------------
    @Override
public UserDTO registerUser(UserDTO userDTO) {
    try {
        // 🧩 Convert UserDTO -> Entity
        User user = modelMapper.map(userDTO, User.class);

        // 🧩 Mã hoá mật khẩu
        user.setPassword(passwordEncoder.encode(userDTO.getPassword()));

        // 🧩 Gán role mặc định USER
        Role role = roleRepo.findById(AppConstants.USER_ID)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "roleId", AppConstants.USER_ID));
        user.getRoles().add(role);

        // 🧩 Lấy thông tin địa chỉ
        AddressDTO addressDTO = userDTO.getAddress();
        if (addressDTO != null) {
            Address address = new Address(
                    addressDTO.getCountry(),
                    addressDTO.getState(),
                    addressDTO.getCity(),
                    addressDTO.getPincode(),
                    addressDTO.getStreet(),
                    addressDTO.getBuildingName()
            );

            // ⚡ Quan trọng: Gán ngược để Hibernate biết quan hệ 2 chiều
            address.setUser(user);

            // ✅ Add vào danh sách address của user
            user.setAddresses(new ArrayList<>(List.of(address)));
        }

        // 🧩 Tạo cart mới cho user
        Cart cart = new Cart();
        user.setCart(cart);

        // 🧩 Lưu user vào database (cascade ALL sẽ tự lưu address & cart)
        User registeredUser = userRepo.save(user);

        // 🧩 Map kết quả trả về
        UserDTO resultDTO = modelMapper.map(registeredUser, UserDTO.class);

        if (registeredUser.getAddresses() != null && !registeredUser.getAddresses().isEmpty()) {
            resultDTO.setAddress(modelMapper.map(
                    registeredUser.getAddresses().get(0), AddressDTO.class));
        }

        // 🧩 Thêm thông tin cart vào response
        CartDTO cartDTO = new CartDTO();
        cartDTO.setCartId(registeredUser.getCart().getCartId());
        cartDTO.setTotalPrice(0.0);
        cartDTO.setProducts(new ArrayList<>());
        resultDTO.setCart(cartDTO);

        return resultDTO;

    } catch (DataIntegrityViolationException e) {
        throw new APIException("User already exists with emailId: " + userDTO.getEmail());
    }
}


    // ------------------------------------------------------
    // ✅ GET ALL USERS (PHÂN TRANG)
    // ------------------------------------------------------
    @Override
    public UserResponse getAllUsers(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Sort sort = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageableDetails = PageRequest.of(pageNumber, pageSize, sort);
        Page<User> pageUsers = userRepo.findAll(pageableDetails);
        List<User> users = pageUsers.getContent();

        if (users.isEmpty()) {
            throw new APIException("No user exists !!!");
        }

        List<UserDTO> userDTOs = users.stream()
                .map(u -> {
                    UserDTO dto = modelMapper.map(u, UserDTO.class);
                    dto.setAddress(
                            modelMapper.map(u.getAddresses().stream().findFirst().orElse(null), AddressDTO.class));

                    // 🧩 Thêm thông tin cart nếu có
                    if (u.getCart() != null) {
                        CartDTO cartDTO = modelMapper.map(u.getCart(), CartDTO.class);
                        
                        // Map cart items to products
                        List<ProductDTO> products = u.getCart().getCartItems().stream()
                                .map(cartItem -> modelMapper.map(cartItem.getProduct(), ProductDTO.class))
                                .collect(Collectors.toList());
                        cartDTO.setProducts(products);
                        dto.setCart(cartDTO);
                    }

                    return dto;
                })
                .collect(Collectors.toList());

        UserResponse response = new UserResponse();
        response.setContent(userDTOs);
        response.setPageNumber(pageUsers.getNumber());
        response.setPageSize(pageUsers.getSize());
        response.setTotalElements(pageUsers.getTotalElements());
        response.setTotalPages(pageUsers.getTotalPages());
        response.setLastPage(pageUsers.isLast());

        return response;
    }

    // ------------------------------------------------------
    // ✅ GET USER BY ID
    // ------------------------------------------------------
    // @Override
    // public UserDTO getUserById(long userId) {
    //     User user = userRepo.findById(userId)
    //             .orElseThrow(() -> new ResourceNotFoundException("User", "userId", userId));
        
    //     UserDTO userDTO = modelMapper.map(user, UserDTO.class);
    //     userDTO.setAddress(modelMapper.map(user.getAddresses().stream().findFirst().orElse(null), AddressDTO.class));

    //     // 🧩 Thêm thông tin cart nếu có
    //     if (user.getCart() != null) {
    //         CartDTO cartDTO = modelMapper.map(user.getCart(), CartDTO.class);
            
    //         List<ProductDTO> products = user.getCart().getCartItems().stream()
    //                 .map(cartItem -> modelMapper.map(cartItem.getProduct(), ProductDTO.class))
    //                 .collect(Collectors.toList());
    //         cartDTO.setProducts(products);
    //         userDTO.setCart(cartDTO);
    //     }
        
    //     return userDTO;
    // }





//     @Override
// public UserDTO getUserById(long userId) {
//     User user = userRepo.findById(userId)
//             .orElseThrow(() -> new ResourceNotFoundException("User", "userId", userId));

//     UserDTO userDTO = modelMapper.map(user, UserDTO.class);

//     // ✅ map danh sách địa chỉ
//     if (user.getAddresses() != null && !user.getAddresses().isEmpty()) {
//         List<AddressDTO> addressDTOs = user.getAddresses().stream()
//                 .map(a -> modelMapper.map(a, AddressDTO.class))
//                 .collect(Collectors.toList());
//         userDTO.setAddresses(addressDTOs);
//     }

//     // ✅ map cart như cũ
//     if (user.getCart() != null) {
//         CartDTO cartDTO = modelMapper.map(user.getCart(), CartDTO.class);
//         List<ProductDTO> products = user.getCart().getCartItems().stream()
//                 .map(cartItem -> modelMapper.map(cartItem.getProduct(), ProductDTO.class))
//                 .collect(Collectors.toList());
//         cartDTO.setProducts(products);
//         userDTO.setCart(cartDTO);
//     }

//     return userDTO;
// }




@Override
public UserDTO getUserById(long userId) {
    User user = userRepo.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "userId", userId));

    // 🔹 Tạo DTO thủ công thay vì rely vào modelMapper
    UserDTO dto = new UserDTO();
    dto.setUserId(user.getUserId());
    dto.setFirstName(user.getFirstName());
    dto.setLastName(user.getLastName());
    dto.setEmail(user.getEmail());
    dto.setMobileNumber(user.getMobileNumber());

  

    // 🔹 Map addresses
    if (user.getAddresses() != null && !user.getAddresses().isEmpty()) {
        dto.setAddresses(
            user.getAddresses().stream()
                .map(a -> modelMapper.map(a, AddressDTO.class))
                .collect(Collectors.toList())
        );
    }



    return dto;
}

    // ------------------------------------------------------
    // ✅ UPDATE USER
    // ------------------------------------------------------
   @Override
public UserDTO updateUser(long userId, UserDTO userDTO) {
    User user = userRepo.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User", "userId", userId));

    // 🧩 Cập nhật thông tin user
    user.setFirstName(userDTO.getFirstName());
    user.setLastName(userDTO.getLastName());
    user.setMobileNumber(userDTO.getMobileNumber());
    user.setEmail(userDTO.getEmail());

    // ✅ Chỉ mã hóa mật khẩu nếu có gửi lên
    if (userDTO.getPassword() != null && !userDTO.getPassword().isBlank()) {
        String encodedPass = passwordEncoder.encode(userDTO.getPassword());
        user.setPassword(encodedPass);
    }

    // 🧩 Cập nhật địa chỉ nếu có
    if (userDTO.getAddress() != null) {
        String country = userDTO.getAddress().getCountry();
        String state = userDTO.getAddress().getState();
        String city = userDTO.getAddress().getCity();
        String pincode = userDTO.getAddress().getPincode();
        String street = userDTO.getAddress().getStreet();
        String buildingName = userDTO.getAddress().getBuildingName();

        Address address = addressRepo.findByCountryAndStateAndCityAndPincodeAndStreetAndBuildingName(
                country, state, city, pincode, street, buildingName);

        if (address == null) {
            address = new Address(country, state, city, pincode, street, buildingName);
            address = addressRepo.save(address);
        }

        user.setAddresses(new ArrayList<>(List.of(address)));
    }

    User updatedUser = userRepo.save(user);

    // 🧩 Map kết quả trả về
    UserDTO resultDTO = modelMapper.map(updatedUser, UserDTO.class);

    if (user.getAddresses() != null && !user.getAddresses().isEmpty()) {
        resultDTO.setAddress(modelMapper.map(
                user.getAddresses().get(0),
                AddressDTO.class
        ));
    }

    // 🧩 Thêm thông tin cart nếu có
    if (user.getCart() != null) {
        CartDTO cartDTO = modelMapper.map(user.getCart(), CartDTO.class);
        List<ProductDTO> products = user.getCart().getCartItems().stream()
                .map(cartItem -> modelMapper.map(cartItem.getProduct(), ProductDTO.class))
                .collect(Collectors.toList());
        cartDTO.setProducts(products);
        resultDTO.setCart(cartDTO);
    }

    return resultDTO;
}

    // ------------------------------------------------------
    // ✅ DELETE USER
    // ------------------------------------------------------
    @Override
    public String deleteUser(long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "userId", userId));

        // ❗ Xóa user (JPA sẽ tự động xóa cart và cart items thông qua cascade)
        userRepo.delete(user);
        return "User with userId = " + userId + " deleted successfully !!!";
    }





    @Override
public UserDTO getUserByEmail(String email) {
    User user = userRepo.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
    return modelMapper.map(user, UserDTO.class);
}

}