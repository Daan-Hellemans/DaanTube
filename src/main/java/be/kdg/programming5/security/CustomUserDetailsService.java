package be.kdg.programming5.security;

import be.kdg.programming5.service.springdata.UserService;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserService userService;

    public CustomUserDetailsService(UserService userService) {
        this.userService = userService;
    }

    @Override
    public @NonNull UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        var userOptional = userService.getUserByName(username);
        return userOptional.map(user -> new User(username, user.getPassword(), List.of()))
                .orElseThrow(() -> new UsernameNotFoundException("Couldn't find '" + username + "'."));
    }
}
