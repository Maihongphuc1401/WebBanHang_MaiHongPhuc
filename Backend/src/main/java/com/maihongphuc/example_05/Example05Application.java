package com.maihongphuc.example_05;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.CommandLineRunner;

import com.maihongphuc.example_05.config.AppConstants;
import com.maihongphuc.example_05.entity.Role;
import com.maihongphuc.example_05.repository.RoleRepo;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

import java.util.List;
import org.modelmapper.ModelMapper;

@SpringBootApplication
@OpenAPIDefinition(
    info = @Info(
        title = "E-Commerce API",
        version = "1.0.0",
        description = "Mai Hồng Phúc - HITC E-Commerce Backend (Swagger + JWT Authorize)",
        contact = @Contact(
            name = "Mai Hồng Phúc",
            email = "maihongphuc@hitc.edu.vn",
            url = "http://localhost:8080/swagger-ui/index.html"
        ),
        license = @License(name = "MIT License")
    ),
    security = {
        @SecurityRequirement(name = "E-Commerce Application") // 🔒 Dùng cho tất cả API
    }
)
@SecurityScheme(
    name = "E-Commerce Application",
    description = "JWT Authorization header using the Bearer scheme. Example: 'Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...'",
    scheme = "bearer",
    type = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    in = SecuritySchemeIn.HEADER
)
public class Example05Application implements CommandLineRunner {

    @Autowired
    private RoleRepo roleRepo;

    public static void main(String[] args) {
        SpringApplication.run(Example05Application.class, args);
    }

    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }

    @Override
    public void run(String... args) {
        try {
            Role adminRole = new Role(AppConstants.ADMIN_ID, "ROLE_ADMIN");
            Role userRole = new Role(AppConstants.USER_ID, "ROLE_USER");

            List<Role> roles = List.of(adminRole, userRole);
            roleRepo.saveAll(roles).forEach(System.out::println);

            System.out.println("✅ Roles initialized successfully!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
