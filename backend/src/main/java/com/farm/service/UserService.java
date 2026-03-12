package com.farm.service;

import com.farm.dto.UserInfoResponse;
import com.farm.entity.User;
import com.farm.entity.FarmLevelConfig;
import com.farm.repository.FarmLevelConfigRepository;
import com.farm.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final FarmLevelConfigRepository farmLevelConfigRepository;

    public UserService(UserRepository userRepository, FarmLevelConfigRepository farmLevelConfigRepository) {
        this.userRepository = userRepository;
        this.farmLevelConfigRepository = farmLevelConfigRepository;
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
    }

    public UserInfoResponse getUserInfo(Long userId) {
        User user = getUserById(userId);
        resetBlessingIfNeeded(user);
        return UserInfoResponse.builder()
                .id(user.getId())
                .phone(user.getPhone())
                .farmLevel(user.getFarmLevel())
                .farmExp(user.getFarmExp())
                .farmCoins(user.getFarmCoins())
                .blessingCount(user.getBlessingCount())
                .build();
    }

    @Transactional
    public void addExpAndCheckLevelUp(User user, long exp) {
        user.setFarmExp(user.getFarmExp() + exp);
        while (true) {
            long required = Math.round(150 * Math.pow(user.getFarmLevel(), 1.7));
            if (user.getFarmExp() >= required) {
                user.setFarmExp(user.getFarmExp() - required);
                user.setFarmLevel(user.getFarmLevel() + 1);
            } else {
                break;
            }
        }
        userRepository.save(user);
    }

    @Transactional
    public void resetBlessingIfNeeded(User user) {
        LocalDate today = LocalDate.now();
        if (user.getBlessingResetDate() == null || user.getBlessingResetDate().isBefore(today)) {
            user.setBlessingCount(10);
            user.setBlessingResetDate(today);
            userRepository.save(user);
        }
    }
}
