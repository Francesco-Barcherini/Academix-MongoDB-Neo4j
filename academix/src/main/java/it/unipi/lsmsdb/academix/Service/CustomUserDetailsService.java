package it.unipi.lsmsdb.academix.Service;

import org.springframework.security.core.userdetails.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.List;

import it.unipi.lsmsdb.academix.Service.UserService;
import it.unipi.lsmsdb.academix.DTO.UserDTO;
import lombok.AllArgsConstructor;

// Simulate fetching from DB
@Service
@AllArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private final UserService userService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserDTO user;
        try {
            user = userService.getUserByUsername(username);
        } catch (Exception e) {
            throw new UsernameNotFoundException("User not found");
        }

        String username_ = user.getUsername();
        String password_ = user.getPasswordHash();
        String role_ = user.getRole();
        UserDetails userDetails = User.withUsername(username_)
                .password(password_)
                .roles(role_)
                .build();
        return userDetails;
    }

    // Dummy implementation – replace with real DB logic
}
