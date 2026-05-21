package com.re.smartacademic.repository;

import com.re.smartacademic.entity.Userprofile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import java.util.Optional;

@Repository
public interface UserProfileRepository extends JpaRepository<Userprofile, Long> {

    @Query("SELECT p FROM Userprofile p WHERE p.user.id = :userId")
    Optional<Userprofile> findByUserId(@Param("userId") Long userId);
}