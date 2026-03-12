package com.farm.controller;

import com.farm.dto.ApiResponse;
import com.farm.dto.FriendAcceptRequest;
import com.farm.dto.FriendAddRequest;
import com.farm.dto.FriendInfoResponse;
import com.farm.dto.PlotResponse;
import com.farm.dto.StealRequest;
import com.farm.dto.StealResponse;
import com.farm.service.FarmService;
import com.farm.service.FriendService;
import com.farm.service.StealService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/friend")
public class FriendController {

    private final FriendService friendService;
    private final FarmService farmService;
    private final StealService stealService;

    public FriendController(FriendService friendService, FarmService farmService, StealService stealService) {
        this.friendService = friendService;
        this.farmService = farmService;
        this.stealService = stealService;
    }

    @GetMapping("/search")
    public ApiResponse<FriendInfoResponse> search(@RequestParam String phone) {
        return ApiResponse.success(friendService.search(phone));
    }

    @PostMapping("/add")
    public ApiResponse<Void> addFriend(Authentication authentication, @RequestBody FriendAddRequest request) {
        Long userId = (Long) authentication.getPrincipal();
        friendService.addFriend(userId, request.getFriendId());
        return ApiResponse.success();
    }

    @PostMapping("/accept")
    public ApiResponse<Void> acceptFriend(Authentication authentication, @RequestBody FriendAcceptRequest request) {
        Long userId = (Long) authentication.getPrincipal();
        friendService.acceptFriend(userId, request.getFriendshipId());
        return ApiResponse.success();
    }

    @GetMapping("/list")
    public ApiResponse<List<FriendInfoResponse>> listFriends(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return ApiResponse.success(friendService.listFriends(userId));
    }

    @GetMapping("/farm")
    public ApiResponse<List<PlotResponse>> viewFriendFarm(Authentication authentication,
                                                          @RequestParam Long friendId) {
        Long userId = (Long) authentication.getPrincipal();
        if (!friendService.areFriends(userId, friendId)) {
            throw new RuntimeException("只能查看好友的农场");
        }
        return ApiResponse.success(farmService.getPlots(friendId));
    }

    @PostMapping("/steal")
    public ApiResponse<StealResponse> steal(Authentication authentication, @RequestBody StealRequest request) {
        Long userId = (Long) authentication.getPrincipal();
        return ApiResponse.success(stealService.steal(userId, request.getFriendId(), request.getPlotIndex()));
    }
}
