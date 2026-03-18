package com.kurvalf.valvetrack.config;

import com.kurvalf.valvetrack.model.User;
import com.kurvalf.valvetrack.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public ApplicationRunner initData() {
        return args -> {
            if (!userRepository.existsByUsername("admin")) {
                User admin = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .fullName("Sistem Yöneticisi")
                    .email("admin@kurvalf.com")
                    .role(User.Role.ADMIN)
                    .build();
                userRepository.save(admin);
                log.info("Admin kullanici olusturuldu: admin / admin123");
            }

            if (!userRepository.existsByUsername("uretim")) {
                User uretim = User.builder()
                    .username("uretim")
                    .password(passwordEncoder.encode("uretim123"))
                    .fullName("Üretim Personeli")
                    .email("uretim@kurvalf.com")
                    .role(User.Role.URETIM)
                    .build();
                userRepository.save(uretim);
                log.info("Uretim kullanici olusturuldu: uretim / uretim123");
            }

            if (!userRepository.existsByUsername("saha")) {
                User saha = User.builder()
                    .username("saha")
                    .password(passwordEncoder.encode("saha123"))
                    .fullName("Saha Teknisyeni")
                    .email("saha@kurvalf.com")
                    .role(User.Role.SAHA)
                    .build();
                userRepository.save(saha);
                log.info("Saha kullanici olusturuldu: saha / saha123");
            }
        };
    }
}
