package it.unipi.lsmsdb.academix.Config.Security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import it.unipi.lsmsdb.academix.DTO.UserDTO; // Import UserDTO
import java.util.List; // Import List
import org.springframework.security.core.authority.SimpleGrantedAuthority; // Import SimpleGrantedAuthority

import java.util.Collection;

public class CustomUserDetails implements UserDetails {

    private final String id;
    private final String username;
    private final String password;
    private final Boolean isAdmin;
    private final String authorId;
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomUserDetails(String id, String username, String password, Boolean isAdmin, String authorId,
            Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.isAdmin = isAdmin;
        this.authorId = authorId;
        this.authorities = authorities;
    }

    public CustomUserDetails(UserDTO userDTO) {
        this.id = userDTO.getId();
        this.username = userDTO.getUsername();
        this.password = userDTO.getPasswordHash();
        this.isAdmin = userDTO.getIsAdmin();
        this.authorId = userDTO.getAuthorId();
        this.authorities = List.of(new SimpleGrantedAuthority(userDTO.getRole()));
    }

    public String getId() {
        return id;
    }

    public Boolean getIsAdmin() {
        return isAdmin;
    }

    public String getAuthorId() {
        return authorId;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
