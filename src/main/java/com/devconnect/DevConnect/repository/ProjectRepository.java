package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    @Query("""
        select distinct p from Project p left join p.members m
        where p.owner.developerId = :id or m.developer.developerId = :id
        """)
    List<Project> byDeveloper(@Param("id") Long id);

    @Query("""
        select distinct p from Project p left join p.owner.skills os
        left join p.members m left join m.developer md left join md.skills ms
        where lower(os.name) = lower(:skill) or lower(ms.name) = lower(:skill)
        """)
    List<Project> bySkill(@Param("skill") String skill);
}
