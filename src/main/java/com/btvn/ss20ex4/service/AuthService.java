package com.btvn.ss20ex4.service;

import com.btvn.ss20ex4.dto.AuthRequest;
import com.btvn.ss20ex4.dto.AuthResponse;
import com.btvn.ss20ex4.dto.RefreshTokenRequest;
import com.btvn.ss20ex4.dto.RegisterRequest;
import com.btvn.ss20ex4.entity.Student;
import com.btvn.ss20ex4.entity.StudentToken;
import com.btvn.ss20ex4.repository.StudentRepository;
import com.btvn.ss20ex4.repository.StudentTokenRepository;
import com.btvn.ss20ex4.security.CustomStudentDetails;
import com.btvn.ss20ex4.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final StudentRepository studentRepository;
    private final StudentTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthService(StudentRepository studentRepository, StudentTokenRepository tokenRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService, AuthenticationManager authenticationManager) {
        this.studentRepository = studentRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    public String register(RegisterRequest request) {
        Student student = new Student();
        student.setEmail(request.email());
        student.setPassword(passwordEncoder.encode(request.password()));
        student.setFullName(request.fullName());
        studentRepository.save(student);
        return "Student registered successfully";
    }

    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        Student student = studentRepository.findByEmail(request.email()).orElseThrow();
        CustomStudentDetails userDetails = new CustomStudentDetails(student);

        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        StudentToken token = new StudentToken();
        token.setStudent(student);
        token.setTokenString(refreshToken);
        token.setExpired(false);
        token.setRevoked(false);
        tokenRepository.save(token);

        return new AuthResponse(accessToken, refreshToken);
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        StudentToken storedToken = tokenRepository.findByTokenString(request.refreshToken())
                .orElseThrow(() -> new RuntimeException("Refresh Token not found"));

        if (storedToken.isExpired() || storedToken.isRevoked()) {
            throw new RuntimeException("Token has been revoked or expired!");
        }

        CustomStudentDetails userDetails = new CustomStudentDetails(storedToken.getStudent());
        if (jwtService.isTokenValid(request.refreshToken(), userDetails)) {
            String newAccessToken = jwtService.generateAccessToken(userDetails);
            return new AuthResponse(newAccessToken, request.refreshToken());
        }
        throw new RuntimeException("Invalid Token");
    }

    public void logout() {
        CustomStudentDetails userDetails = (CustomStudentDetails) SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();
        Long studentId = userDetails.getStudent().getId();

        List<StudentToken> validTokens = tokenRepository.findAllValidTokensByStudent(studentId);

        validTokens.stream().forEach(token -> {
            token.setRevoked(true);
            token.setExpired(true);
        });
        tokenRepository.saveAll(validTokens);

        SecurityContextHolder.clearContext();
    }
}