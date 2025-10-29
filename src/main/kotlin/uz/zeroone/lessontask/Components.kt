package uz.zeroone.lessontask

import org.springframework.boot.CommandLineRunner
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component
import java.math.BigDecimal

@Component
class UserLoader(
    private val userRepository: UserRepository,
    private val passwordEncoder: BCryptPasswordEncoder
) : CommandLineRunner {
    override fun run(vararg args: String?) {
        if (!userRepository.existsByUsername("Admin") ) {
            val defaultPassword = "ABD#321"
            val devUser = User(
                "Admin", "Admin",passwordEncoder.encode(defaultPassword), balance = BigDecimal.ZERO,Role.ADMIN)

            userRepository.save(devUser)
        }
    }
}