package be.kdg.programming5.service.springdata;

import be.kdg.programming5.domain.User;
import be.kdg.programming5.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> getUserByName(String username) {
        return userRepository.findByUsername(username);
    }
}
