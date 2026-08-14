package s21198.musicrecommendationsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import s21198.musicrecommendationsystem.model.AppUser;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Integer> {

    Optional<AppUser> findByEmail(String email);
}
