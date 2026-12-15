package fr.jrlelo.bnaiss.profiles;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProfileRepository extends JpaRepository<Profile, Integer> {

    @org.springframework.data.jpa.repository.Query("select p from Profile p where p.email = :email and p.password is not null")
    Optional<Profile> findByEmail(@org.springframework.data.repository.query.Param("email") String email);

    @org.springframework.data.jpa.repository.Query("select count(p) > 0 from Profile p where p.email = :email and p.password is not null")
    boolean existsByEmail(@org.springframework.data.repository.query.Param("email") String email);
}
