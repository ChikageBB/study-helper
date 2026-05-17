package ru.itis.studyhelper.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.itis.studyhelper.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    // топ пользователей по репутации с подзапросом
    // только те кто хотя бы раз принял ответ (имеет закрытые запросы)
    @Query("""
            SELECT u FROM User u
            WHERE u.reputationPoints > 0
              AND u.id IN (
                  SELECT hr.author.id FROM HelpRequest hr WHERE hr.status = 'CLOSED'
              )
            ORDER BY u.reputationPoints DESC
            """)
    List<User> findTopActiveUsersByReputation();

    @Modifying
    @Query("UPDATE User u SET u.reputationPoints = u.reputationPoints + :points WHERE u.id = :id")
    void addReputationPoints(@Param("id") Long id, @Param("points") int points);
}
