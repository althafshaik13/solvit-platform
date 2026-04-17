package com.althaf.solvit.problem.service;

import com.althaf.solvit.problem.dto.*;
import com.althaf.solvit.problem.entity.*;
import com.althaf.solvit.problem.enums.*;
import com.althaf.solvit.problem.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service @Slf4j @RequiredArgsConstructor
public class ProblemService {

    private final ProblemRepository problemRepository;
    private final ProblemBidRepository bidRepository;
    private final AiResolver aiResolver;
    private final StringRedisTemplate redisTemplate;
    private final RestTemplate restTemplate;

    @Value("${notification.service.url}") private String notificationServiceUrl;
    @Value("${user.service.url}") private String userServiceUrl;

    @Transactional
    public ProblemResponse postProblem(PostProblemRequest request) {
        // Generate AI actionable steps immediately
        String steps = aiResolver.generateSteps(request.getCategory());

        Problem problem = Problem.builder()
            .userId(request.getUserId())
            .title(request.getTitle())
            .description(request.getDescription())
            .category(request.getCategory())
            .urgency(request.getUrgency())
            .city(request.getCity())
            .state(request.getState())
            .aiActionableSteps(steps)
            .build();

        problem = problemRepository.save(problem);

        // Cache problem in Redis for fast solver matching (TTL 2 hours)
        redisTemplate.opsForValue().set(
            "problem:" + problem.getId(),
            problem.getCategory().name() + ":" + problem.getCity(),
            Duration.ofHours(2)
        );

        // Async: notify user with actionable steps immediately
        sendActionableStepsAsync(problem);

        // Async: find and notify available solvers
        matchSolversAsync(problem);

        log.info("Problem posted: {} | category: {} | city: {}", problem.getId(), problem.getCategory(), problem.getCity());
        return toResponse(problem);
    }

    @Async
    public void sendActionableStepsAsync(Problem problem) {
        try {
            Map<String, String> notifReq = Map.of(
                "recipient", problem.getUserId(),
                "channel", "PUSH",
                "subject", "SolvIt — Immediate steps for: " + problem.getTitle(),
                "body", problem.getAiActionableSteps(),
                "referenceId", problem.getId()
            );
            restTemplate.postForObject(notificationServiceUrl + "/api/notifications/send", notifReq, Map.class);
            log.info("Actionable steps sent to user: {}", problem.getUserId());
        } catch (Exception e) {
            log.error("Failed to send actionable steps: {}", e.getMessage());
        }
    }

    @Async
    public void matchSolversAsync(Problem problem) {
        try {
            // Find available solvers in same city with matching skill
            String solversUrl = userServiceUrl + "/api/users/solvers?category=" + problem.getCategory().name() + "&city=" + problem.getCity();
            List solvers = restTemplate.getForObject(solversUrl, List.class);

            if (solvers != null && !solvers.isEmpty()) {
                problem.setStatus(ProblemStatus.MATCHING);
                problemRepository.save(problem);
                log.info("Found {} solvers for problem: {}", solvers.size(), problem.getId());

                // Notify each solver
                for (Object solver : solvers) {
                    if (solver instanceof Map<?, ?> s) {
                        try {
                            Map<String, String> notifReq = Map.of(
                                "recipient", s.get("id").toString(),
                                "channel", "PUSH",
                                "subject", "New problem in " + problem.getCity() + ": " + problem.getTitle(),
                                "body", "Category: " + problem.getCategory() + " | Urgency: " + problem.getUrgency() + "\n" + problem.getDescription(),
                                "referenceId", problem.getId()
                            );
                            restTemplate.postForObject(notificationServiceUrl + "/api/notifications/send", notifReq, Map.class);
                        } catch (Exception e) {
                            log.error("Failed to notify solver: {}", e.getMessage());
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Solver matching failed: {}", e.getMessage());
        }
    }

    @Transactional
    public ProblemResponse placeBid(String problemId, PlaceBidRequest request) {
        Problem problem = problemRepository.findById(problemId)
            .orElseThrow(() -> new RuntimeException("Problem not found: " + problemId));

        if (problem.getStatus() == ProblemStatus.RESOLVED || problem.getStatus() == ProblemStatus.CANCELLED)
            throw new RuntimeException("Problem is no longer accepting bids");

        ProblemBid bid = ProblemBid.builder()
            .problem(problem).solverId(request.getSolverId())
            .solverName(request.getSolverName()).quotedPrice(request.getQuotedPrice())
            .message(request.getMessage()).estimatedMinutes(request.getEstimatedMinutes())
            .build();
        bidRepository.save(bid);

        log.info("Bid placed by solver: {} for problem: {} at price: {}", request.getSolverId(), problemId, request.getQuotedPrice());
        return toResponse(problem);
    }

    @Transactional
    public ProblemResponse acceptBid(String problemId, String bidId) {
        Problem problem = problemRepository.findById(problemId)
            .orElseThrow(() -> new RuntimeException("Problem not found"));
        ProblemBid bid = bidRepository.findById(bidId)
            .orElseThrow(() -> new RuntimeException("Bid not found"));

        bid.setStatus(BidStatus.ACCEPTED);
        bidRepository.save(bid);

        problem.setAssignedSolverId(bid.getSolverId());
        problem.setQuotedPrice(bid.getQuotedPrice());
        problem.setStatus(ProblemStatus.SOLVER_ASSIGNED);
        problemRepository.save(problem);

        log.info("Bid accepted: solver {} assigned to problem {}", bid.getSolverId(), problemId);
        return toResponse(problem);
    }

    @Transactional
    public ProblemResponse markResolved(String problemId, String paymentOrderId) {
        Problem problem = problemRepository.findById(problemId)
            .orElseThrow(() -> new RuntimeException("Problem not found"));
        problem.setStatus(ProblemStatus.RESOLVED);
        problem.setPaymentOrderId(paymentOrderId);
        problem.setResolvedAt(java.time.LocalDateTime.now());
        redisTemplate.delete("problem:" + problemId);
        return toResponse(problemRepository.save(problem));
    }

    public List<ProblemResponse> getUserProblems(String userId) {
        return problemRepository.findByUserId(userId).stream().map(this::toResponse).toList();
    }

    public List<ProblemBid> getProblemBids(String problemId) {
        return bidRepository.findByProblemId(problemId);
    }

    private ProblemResponse toResponse(Problem p) {
        return ProblemResponse.builder()
            .id(p.getId()).userId(p.getUserId()).title(p.getTitle())
            .description(p.getDescription()).city(p.getCity())
            .category(p.getCategory()).urgency(p.getUrgency())
            .status(p.getStatus()).assignedSolverId(p.getAssignedSolverId())
            .quotedPrice(p.getQuotedPrice()).aiActionableSteps(p.getAiActionableSteps())
            .createdAt(p.getCreatedAt()).build();
    }
}
