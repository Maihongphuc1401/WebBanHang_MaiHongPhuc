package com.maihongphuc.example_05.payloads;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import com.maihongphuc.example_05.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    private long userId;
    private String firstName;
    private String lastName;
    private String email;
    private String mobileNumber;
    private String password;
    private Set<Role> roles = new HashSet<>();
    private AddressDTO address;
    private CartDTO cart;
    private List<AddressDTO> addresses;

}
