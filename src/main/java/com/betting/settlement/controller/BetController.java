package com.betting.settlement.controller;

import com.betting.settlement.model.Bet;
import com.betting.settlement.request.BetPlacementRequest;
import com.betting.settlement.response.ApiResponse;
import com.betting.settlement.response.ResponseFactory;
import com.betting.settlement.service.BetPlacementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/v1/bets")
public class BetController {

    private final BetPlacementService betPlacementService;
    private final ResponseFactory responseFactory;

    public BetController(BetPlacementService betPlacementService,
                         ResponseFactory responseFactory) {
        this.betPlacementService = betPlacementService;
        this.responseFactory = responseFactory;
    }

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<Bet>> createBet(
            @Valid @RequestBody BetPlacementRequest request) {

        Bet created = betPlacementService.createBet(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(responseFactory.success("Bet created successfully.", created, HttpStatus.CREATED));
    }

    @GetMapping(value = "/{betId}")
    public ResponseEntity<ApiResponse<Bet>> getBetById(@PathVariable("betId") String betId) {
        Bet bet = betPlacementService.getBetById(betId);

        return ResponseEntity.ok(
                responseFactory.success("Bet fetched successfully.", bet, HttpStatus.OK)
        );
    }
}


