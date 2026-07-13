package com.maihongphuc.example_05.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.maihongphuc.example_05.config.AppConstants;
import com.maihongphuc.example_05.entity.Address;
import com.maihongphuc.example_05.exceptions.ResourceNotFoundException;
import com.maihongphuc.example_05.payloads.AddressDTO;
import com.maihongphuc.example_05.payloads.UserDTO;
import com.maihongphuc.example_05.payloads.UserResponse;
import com.maihongphuc.example_05.repository.AddressRepo;
import com.maihongphuc.example_05.service.UserService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.modelmapper.ModelMapper;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "E-Commerce Application")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private AddressRepo addressRepo;

    @Autowired
    private ModelMapper modelMapper;

    // 🧩 Lấy tất cả user (admin)
    @GetMapping("/admin/users")
    public ResponseEntity<UserResponse> getUsers(
            @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_USERS_BY, required = false) String sortBy,
            @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder) {

        UserResponse userResponse = userService.getAllUsers(pageNumber, pageSize, sortBy, sortOrder);
        return new ResponseEntity<>(userResponse, HttpStatus.OK);
    }

    // 🧩 Lấy user theo ID
    @GetMapping("/public/users/{userId}")
    public ResponseEntity<UserDTO> getUser(@PathVariable Long userId) {
        UserDTO user = userService.getUserById(userId);
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    // 🧩 Cập nhật user
    @PutMapping("/public/users/{userId}")
    public ResponseEntity<UserDTO> updateUser(@RequestBody UserDTO userDTO, @PathVariable Long userId) {
        UserDTO updatedUser = userService.updateUser(userId, userDTO);
        return new ResponseEntity<>(updatedUser, HttpStatus.OK);
    }

    // 🧩 Xóa user
    @DeleteMapping("/admin/users/{userId}")
    public ResponseEntity<String> deleteUser(@PathVariable Long userId) {
        String status = userService.deleteUser(userId);
        return new ResponseEntity<>(status, HttpStatus.OK);
    }

    // ✅ Thêm mới địa chỉ cho user
    @PostMapping("/public/users/{userId}/addresses")
    public ResponseEntity<AddressDTO> addAddress(
            @PathVariable Long userId,
            @RequestBody AddressDTO addressDTO) {

        UserDTO user = userService.getUserById(userId);
        Address address = new Address(
                addressDTO.getCountry(),
                addressDTO.getState(),
                addressDTO.getCity(),
                addressDTO.getPincode(),
                addressDTO.getStreet(),
                addressDTO.getBuildingName()
        );

        address.setUser(new com.maihongphuc.example_05.entity.User());
        address.getUser().setUserId(userId);

        Address savedAddress = addressRepo.save(address);
        AddressDTO result = modelMapper.map(savedAddress, AddressDTO.class);
        return new ResponseEntity<>(result, HttpStatus.CREATED);
    }

    // ✅ Cập nhật địa chỉ
    @PutMapping("/public/users/{userId}/addresses/{addressId}")
    public ResponseEntity<AddressDTO> updateAddress(
            @PathVariable Long userId,
            @PathVariable Long addressId,
            @RequestBody AddressDTO addressDTO) {

        Address address = addressRepo.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "addressId", addressId));

        address.setCountry(addressDTO.getCountry());
        address.setState(addressDTO.getState());
        address.setCity(addressDTO.getCity());
        address.setPincode(addressDTO.getPincode());
        address.setStreet(addressDTO.getStreet());
        address.setBuildingName(addressDTO.getBuildingName());

        Address updated = addressRepo.save(address);
        AddressDTO result = modelMapper.map(updated, AddressDTO.class);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    // ✅ Xóa địa chỉ
    @DeleteMapping("/public/users/{userId}/addresses/{addressId}")
    public ResponseEntity<String> deleteAddress(
            @PathVariable Long userId,
            @PathVariable Long addressId) {

        Address address = addressRepo.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "addressId", addressId));

        addressRepo.delete(address);
        return new ResponseEntity<>("Đã xóa địa chỉ thành công!", HttpStatus.OK);
    }

   

    // ✅ Lấy danh sách địa chỉ theo userId
@GetMapping("/public/users/{userId}/addresses")
public ResponseEntity<List<AddressDTO>> getAddressesByUserId(@PathVariable Long userId) {
    UserDTO user = userService.getUserById(userId);
    if (user.getAddresses() == null || user.getAddresses().isEmpty()) {
        return ResponseEntity.ok(List.of());
    }
    return ResponseEntity.ok(user.getAddresses());
}

}
