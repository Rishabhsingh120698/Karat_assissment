package com.discover.authorization.utility;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordCheck {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

        String rawPassword = "15cse145";

        String storedHash =
                "$2a$12$e2FMnb3hUOHCI.ba7RO4y.6sY.qYlANQEfhl1ECwn3VrGYxKmSuQm";

        
        boolean matches =
                encoder.matches(rawPassword, storedHash);

        System.out.println("Password matches: " + matches);
    }
    
}


class PasswordGenerator {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

        String newPassword = "Password123@";

        String encryptedPassword =
                encoder.encode(newPassword);

        System.out.println("New BCrypt Hash:");
        System.out.println(encryptedPassword);
    }
}