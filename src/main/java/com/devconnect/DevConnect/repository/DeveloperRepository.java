package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DeveloperRepository extends JpaRepository<Developer, Long> {
    List<Developer> findByEmailIgnoreCaseOrPhoneNumber(String email, String phoneNumber);

    @Query("select distinct d from Developer d join d.skills s where lower(s.name) = lower(:skill)")
    List<Developer> bySkill(@Param("skill") String skill);
}
