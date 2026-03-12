package com.farm.service;

import com.farm.dto.SeedResponse;
import com.farm.entity.CropConfig;
import com.farm.entity.User;
import com.farm.repository.CropConfigRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShopService {

    private final CropConfigRepository cropConfigRepository;
    private final UserService userService;

    public ShopService(CropConfigRepository cropConfigRepository, UserService userService) {
        this.cropConfigRepository = cropConfigRepository;
        this.userService = userService;
    }

    public List<SeedResponse> getAvailableSeeds(Long userId) {
        User user = userService.getUserById(userId);
        List<CropConfig> configs = cropConfigRepository
                .findByLevelRequiredLessThanEqualOrderByLevelRequiredAscIdAsc(user.getFarmLevel());
        return configs.stream().map(this::toSeedResponse).collect(Collectors.toList());
    }

    private SeedResponse toSeedResponse(CropConfig config) {
        return SeedResponse.builder()
                .id(config.getId())
                .name(config.getName())
                .levelRequired(config.getLevelRequired())
                .baseMatureMinutes(config.getBaseMatureMinutes())
                .seedCost(config.getSeedCost())
                .harvestExp(config.getHarvestExp())
                .harvestCoins(config.getHarvestCoins())
                .cropType(config.getCropType() != null ? config.getCropType().getValue() : null)
                .build();
    }
}
