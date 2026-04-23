package com.smartload.controller;

import com.smartload.model.OptimizeRequest;
import com.smartload.model.OptimizeResponse;
import com.smartload.service.LoadOptimizerService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/load-optimizer")
public class LoadOptimizerController {

    private static final Logger log = LoggerFactory.getLogger(LoadOptimizerController.class);

    private final LoadOptimizerService optimizerService;

    public LoadOptimizerController(LoadOptimizerService optimizerService) {
        this.optimizerService = optimizerService;
    }

    @PostMapping("/optimize")
    public ResponseEntity<OptimizeResponse> optimize(@Valid @RequestBody OptimizeRequest request) {
        log.info("Optimize request for truck={}, orders={}", request.getTruck().getId(), request.getOrders().size());

        OptimizeResponse response = optimizerService.optimize(request);

        log.info("Best selection: {} orders, payout={} cents", response.getSelectedOrderIds().size(), response.getTotalPayoutCents());
        return ResponseEntity.ok(response);
    }
}
