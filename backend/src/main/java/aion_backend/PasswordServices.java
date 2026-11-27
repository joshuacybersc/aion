package aion_backend;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service 
public class PasswordServices {
    private final PasswordEncoder passwordEncoder;

    public PasswordServices(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }
    public String hashPassword(String senha) {
        return passwordEncoder.encode(senha);
    }
    public boolean verificarSenha(String senha, String hash) {
        return passwordEncoder.matches(senha, hash);
    }
}
