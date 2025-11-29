package com.product.product.controller;

import com.product.product.dto.*;
import com.product.product.models.*;
import com.product.product.repository.*;
import com.product.product.services.RoleService;
import com.product.product.security.JwtUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UsersRepository userRepository;

    @Autowired
    RoleService roleService;

    @Autowired
    CustomerRepository customerRepository;

    @Autowired
    SellerRepository sellerRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        Users userDetails = (Users) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());

        return ResponseEntity.ok(new JwtResponse(jwt,
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getEmail(),
                userDetails.getFirstName(),
                userDetails.getLastName(),
                userDetails.getPhone(),
                userDetails.getUserType(),
                roles));
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Error: Username is already taken!"));
        }

        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            return ResponseEntity
                    .badRequest()
                    .body(new MessageResponse("Error: Email is already in use!"));
        }

        // Create new user's account
        Users user = new Users();
        user.setUsername(signUpRequest.getUsername());
        user.setEmail(signUpRequest.getEmail());
        user.setPassword(encoder.encode(signUpRequest.getPassword()));
        user.setFirstName(signUpRequest.getFirstName());
        user.setLastName(signUpRequest.getLastName());
        user.setPhone(signUpRequest.getPhone());
        user.setUserType(signUpRequest.getUserType());

        Set<Role> roles = new HashSet<>();
        Role userRole = roleService.getRoleByName(signUpRequest.getUserType().name())
                .orElseGet(() -> {
                    Role newRole = new Role();
                    newRole.setName(signUpRequest.getUserType().name());
                    return roleService.saveRole(newRole);
                });
        roles.add(userRole);
        user.setRoles(roles);

        Users savedUser = userRepository.save(user);

        // Create profile based on user type
        if (signUpRequest.getUserType() == Users.UserType.BUYER) {
            Customer customer = new Customer();
            customer.setName(signUpRequest.getFirstName() + " " + signUpRequest.getLastName());
            customer.setEmail(signUpRequest.getEmail());
            customer.setPhone(signUpRequest.getPhone());
            customer.setUser(savedUser);
            customerRepository.save(customer);
        } else if (signUpRequest.getUserType() == Users.UserType.SELLER) {
            Seller seller = new Seller();
            seller.setCompanyName(signUpRequest.getCompanyName());
            seller.setBusinessEmail(signUpRequest.getBusinessEmail() != null ? 
                    signUpRequest.getBusinessEmail() : signUpRequest.getEmail());
            seller.setBusinessPhone(signUpRequest.getBusinessPhone() != null ? 
                    signUpRequest.getBusinessPhone() : signUpRequest.getPhone());
            seller.setBusinessAddress(signUpRequest.getBusinessAddress());
            seller.setDescription(signUpRequest.getDescription());
            seller.setUser(savedUser);
            sellerRepository.save(seller);
        }

        return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
    }
}
