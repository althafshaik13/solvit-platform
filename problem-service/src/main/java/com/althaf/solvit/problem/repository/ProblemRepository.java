package com.althaf.solvit.problem.repository;
import com.althaf.solvit.problem.entity.Problem;
import com.althaf.solvit.problem.enums.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ProblemRepository extends JpaRepository<Problem, String> {
    List<Problem> findByUserId(String userId);
    List<Problem> findByStatusAndCategoryAndCity(ProblemStatus status, ProblemCategory category, String city);
    List<Problem> findByAssignedSolverId(String solverId);
}
