package s21198.musicrecommendationsystem.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import s21198.musicrecommendationsystem.dto.request.LoginRequestDto;
import s21198.musicrecommendationsystem.dto.request.RegisterRequestDto;
import s21198.musicrecommendationsystem.dto.response.LoginResponseDto;
import s21198.musicrecommendationsystem.model.AppUser;
import s21198.musicrecommendationsystem.repository.AppUserRepository;
import s21198.musicrecommendationsystem.security.JwtService;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public void register(RegisterRequestDto registerRequestDto) {

        if (appUserRepository.findByEmail(registerRequestDto.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        AppUser user = AppUser.builder()
                .email(registerRequestDto.getEmail())
                .passwordHash(passwordEncoder.encode(registerRequestDto.getPassword()))
                .build();

        appUserRepository.save(user);
    }

    public LoginResponseDto login(LoginRequestDto loginRequestDto) {
        AppUser appUser = appUserRepository.findByEmail(loginRequestDto.getEmail())
                .orElseThrow(() -> new RuntimeException("Email not found"));

        boolean passwordMatches = passwordEncoder.matches(
                loginRequestDto.getPassword(),
                appUser.getPasswordHash()
        );

        if (!passwordMatches) {
            throw new RuntimeException("Password does not match");
        }

        String token = jwtService.generateToken(appUser.getEmail());

        return new LoginResponseDto(token);
    }
}
