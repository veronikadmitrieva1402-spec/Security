package ru.mirea.security.config;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.mirea.security.repository.UserRepository;
@Configuration
public class AdminBootstrap {
 @Bean ApplicationRunner bootstrap(UserRepository users, PasswordEncoder encoder, @Value("${BOOTSTRAP_ADMIN_PASSWORD:}") String password) {
  return args -> { if (!password.isBlank()) users.findByUsername("admin").ifPresent(u -> { if (u.getPassword().length()!=60 || u.getPassword().startsWith("$2a$10$wT4K1")) { u.setPassword(encoder.encode(password)); u.setMustChangePassword(true); users.save(u); } }); };
 }
}
