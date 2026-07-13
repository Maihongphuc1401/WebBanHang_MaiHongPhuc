package com.maihongphuc.example_05.entity;

import java.util.*;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long userId;

    @Size(min = 2, max = 30)
    @Pattern(regexp = "^[\\p{L} ]+$", message = "Tên chỉ được chứa ký tự chữ cái")
    private String firstName;

    @Size(min = 2, max = 30)
    @Pattern(regexp = "^[\\p{L} ]+$", message = "Tên chỉ được chứa ký tự chữ cái")
    private String lastName;

    @Email
    @Column(unique = true, nullable = false)
    private String email;

    @Size(min = 10, max = 10)
    @Pattern(regexp = "^[0-9]+$")
    private String mobileNumber;

    @NotBlank
    private String password;

    // ✅ Roles
    @ManyToMany(cascade = { CascadeType.PERSIST, CascadeType.MERGE }, fetch = FetchType.EAGER)
    @JoinTable(name = "user_role",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    // ✅ 1-n với Address
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference // ✅ user → addresses (bên chính)
    private List<Address> addresses = new ArrayList<>();

    // ✅ 1-1 với Cart
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference // ✅ user → cart (bên chính)
    private Cart cart;

    // ✅ Phương thức tiện ích
    public void addAddress(Address address) {
        addresses.add(address);
        address.setUser(this);
    }

    public void setCart(Cart cart) {
        this.cart = cart;
        if (cart != null) {
            cart.setUser(this);
        }
    }
}
