package com.althaf.solvit.problem.controller;

import com.althaf.solvit.problem.dto.*;
import com.althaf.solvit.problem.entity.ProblemBid;
import com.althaf.solvit.problem.service.ProblemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/problems") @RequiredArgsConstructor
public class ProblemController {

    private final ProblemService problemService;

    @PostMapping
    public ResponseEntity<ProblemResponse> post(@Valid @RequestBody PostProblemRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(problemService.postProblem(req));
    }

    @PostMapping("/{id}/bids")
    public ResponseEntity<ProblemResponse> bid(@PathVariable String id, @Valid @RequestBody PlaceBidRequest req) {
        return ResponseEntity.ok(problemService.placeBid(id, req));
    }

    @PutMapping("/{id}/bids/{bidId}/accept")
    public ResponseEntity<ProblemResponse> acceptBid(@PathVariable String id, @PathVariable String bidId) {
        return ResponseEntity.ok(problemService.acceptBid(id, bidId));
    }

    @PutMapping("/{id}/resolve")
    public ResponseEntity<ProblemResponse> resolve(@PathVariable String id, @RequestParam String paymentOrderId) {
        return ResponseEntity.ok(problemService.markResolved(id, paymentOrderId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ProblemResponse>> byUser(@PathVariable String userId) {
        return ResponseEntity.ok(problemService.getUserProblems(userId));
    }

    @GetMapping("/{id}/bids")
    public ResponseEntity<List<ProblemBid>> getBids(@PathVariable String id) {
        return ResponseEntity.ok(problemService.getProblemBids(id));
    }
}
