package com.althaf.solvit.problem.repository;
import com.althaf.solvit.problem.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ProblemBidRepository extends JpaRepository<ProblemBid, String> {
    List<ProblemBid> findByProblemId(String problemId);
    List<ProblemBid> findBySolverId(String solverId);
}
