package br.com.delivery.auth.service;

import br.com.delivery.auth.dto.AuthDtos.*;
import br.com.delivery.auth.entity.Usuario;
import br.com.delivery.auth.repository.UsuarioRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class AuthService {
    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;
    @Value("${app.jwt.secret}")
    private String secret;
    @Value("${app.jwt.expiration-ms}")
    private long expiration;

    public AuthService(UsuarioRepository repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    public void cadastrar(Cadastro dto) {
        if (repo.existsByEmail(dto.email())) throw new IllegalArgumentException("E-mail já cadastrado");
        repo.save(new Usuario(dto.email(), encoder.encode(dto.senha())));
    }

    public Token login(Login dto) {
        Usuario u = repo.findByEmail(dto.email()).orElseThrow(() -> new IllegalArgumentException("Credenciais inválidas"));
        if (!encoder.matches(dto.senha(), u.getSenha())) throw new IllegalArgumentException("Credenciais inválidas");
        long now = System.currentTimeMillis();
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder().setSubject(u.getEmail()).setIssuedAt(new Date(now)).setExpiration(new Date(now + expiration)).signWith(key, SignatureAlgorithm.HS256).compact();
        return new Token(token, "Bearer", expiration / 1000);
    }
}
