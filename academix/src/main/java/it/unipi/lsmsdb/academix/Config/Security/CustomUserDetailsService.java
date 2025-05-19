package it.unipi.lsmsdb.academix.Config.Security;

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
    public CustomUserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserDTO user;
        try {
            user = userService.getUserByUsername(username);
        } catch (Exception e) {
            throw new UsernameNotFoundException("User not found");
        }

        return new CustomUserDetails(user);
    }

    // Dummy implementation – replace with real DB logic
}
