package com.farm.controller;

import com.farm.dto.ApiResponse;
import com.farm.dto.BlessRequest;
import com.farm.dto.BlessResponse;
import com.farm.dto.HarvestRequest;
import com.farm.dto.HarvestResponse;
import com.farm.dto.PlantRequest;
import com.farm.dto.PlotResponse;
import com.farm.dto.TillRequest;
import com.farm.dto.WaterRequest;
import com.farm.service.FarmService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/farm")
public class FarmController {

    private final FarmService farmService;

    public FarmController(FarmService farmService) {
        this.farmService = farmService;
    }

    @GetMapping("/plots")
    public ApiResponse<List<PlotResponse>> getPlots(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return ApiResponse.success(farmService.getPlots(userId));
    }

    @PostMapping("/plant")
    public ApiResponse<Void> plant(Authentication authentication, @RequestBody PlantRequest request) {
        Long userId = (Long) authentication.getPrincipal();
        farmService.plant(userId, request);
        return ApiResponse.success();
    }

    @PostMapping("/water")
    public ApiResponse<Void> water(Authentication authentication, @RequestBody WaterRequest request) {
        Long userId = (Long) authentication.getPrincipal();
        farmService.water(userId, request.getPlotIndex());
        return ApiResponse.success();
    }

    @PostMapping("/harvest")
    public ApiResponse<HarvestResponse> harvest(Authentication authentication, @RequestBody HarvestRequest request) {
        Long userId = (Long) authentication.getPrincipal();
        return ApiResponse.success(farmService.harvest(userId, request.getPlotIndex()));
    }

    @PostMapping("/till")
    public ApiResponse<Void> till(Authentication authentication, @RequestBody TillRequest request) {
        Long userId = (Long) authentication.getPrincipal();
        farmService.till(userId, request.getPlotIndex());
        return ApiResponse.success();
    }

    @PostMapping("/bless")
    public ApiResponse<BlessResponse> bless(Authentication authentication, @RequestBody BlessRequest request) {
        Long userId = (Long) authentication.getPrincipal();
        return ApiResponse.success(farmService.bless(userId, request.getPlotIndex()));
    }
}
