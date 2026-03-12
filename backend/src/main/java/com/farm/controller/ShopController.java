package com.farm.controller;

import com.farm.dto.ApiResponse;
import com.farm.dto.HarvestRequest;
import com.farm.dto.HarvestResponse;
import com.farm.dto.SeedResponse;
import com.farm.service.FarmService;
import com.farm.service.ShopService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/shop")
public class ShopController {

    private final ShopService shopService;
    private final FarmService farmService;

    public ShopController(ShopService shopService, FarmService farmService) {
        this.shopService = shopService;
        this.farmService = farmService;
    }

    @GetMapping("/seeds")
    public ApiResponse<List<SeedResponse>> getSeeds(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return ApiResponse.success(shopService.getAvailableSeeds(userId));
    }

    @PostMapping("/sell")
    public ApiResponse<HarvestResponse> sell(Authentication authentication, @RequestBody HarvestRequest request) {
        Long userId = (Long) authentication.getPrincipal();
        return ApiResponse.success(farmService.harvest(userId, request.getPlotIndex()));
    }
}
