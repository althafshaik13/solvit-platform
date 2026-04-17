package com.althaf.solvit.user.repository;
import com.althaf.solvit.user.entity.SolverSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SolverSkillRepository extends JpaRepository<SolverSkill, String> {
    List<SolverSkill> findBySolverId(String solverId);
}
