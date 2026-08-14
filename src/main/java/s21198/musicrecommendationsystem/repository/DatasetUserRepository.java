package s21198.musicrecommendationsystem.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import s21198.musicrecommendationsystem.model.DatasetUser;

import java.util.Optional;

public interface DatasetUserRepository extends JpaRepository<DatasetUser, Integer> {
    Optional<DatasetUser> findByUserId(String userId);
}
