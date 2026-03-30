package be.kdg.programming5.service.springdata;

import be.kdg.programming5.domain.User;
import be.kdg.programming5.domain.UserRole;
import be.kdg.programming5.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<User> getUserByName(String username) {
        return userRepository.findByUsername(username);
    }

    public User register(String username, String password) {
        User user = new User(username, passwordEncoder.encode(password), UserRole.USER);
        return userRepository.save(user);
    }
}
