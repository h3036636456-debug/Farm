package com.farm.service;

import com.farm.dto.FriendInfoResponse;
import com.farm.entity.Friendship;
import com.farm.entity.User;
import com.farm.entity.enums.FriendshipStatus;
import com.farm.repository.FriendshipRepository;
import com.farm.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class FriendService {

    private final UserRepository userRepository;
    private final FriendshipRepository friendshipRepository;

    public FriendService(UserRepository userRepository, FriendshipRepository friendshipRepository) {
        this.userRepository = userRepository;
        this.friendshipRepository = friendshipRepository;
    }

    public FriendInfoResponse search(String phone) {
        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return FriendInfoResponse.builder()
                .userId(user.getId())
                .phone(user.getPhone())
                .farmLevel(user.getFarmLevel())
                .build();
    }

    @Transactional
    public void addFriend(Long userId, Long friendId) {
        if (userId.equals(friendId)) {
            throw new RuntimeException("不能添加自己为好友");
        }
        if (friendshipRepository.findByUser_IdAndFriend_Id(userId, friendId).isPresent()) {
            throw new RuntimeException("已发送过好友请求");
        }
        if (friendshipRepository.findByUser_IdAndFriend_Id(friendId, userId).isPresent()) {
            throw new RuntimeException("对方已向你发送好友请求");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        User friend = userRepository.findById(friendId)
                .orElseThrow(() -> new RuntimeException("目标用户不存在"));

        friendshipRepository.save(Friendship.builder()
                .user(user)
                .friend(friend)
                .build());
    }

    @Transactional
    public void acceptFriend(Long userId, Long friendshipId) {
        Friendship f = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new RuntimeException("好友请求不存在"));
        if (!f.getFriend().getId().equals(userId)) {
            throw new RuntimeException("无权操作此请求");
        }
        if (f.getStatus() != FriendshipStatus.PENDING) {
            throw new RuntimeException("请求已处理");
        }
        f.setStatus(FriendshipStatus.ACCEPTED);
        friendshipRepository.save(f);
    }

    public List<FriendInfoResponse> listFriends(Long userId) {
        List<FriendInfoResponse> result = new ArrayList<>();

        friendshipRepository.findAllByUser_IdAndStatus(userId, FriendshipStatus.ACCEPTED)
                .forEach(f -> result.add(FriendInfoResponse.builder()
                        .friendshipId(f.getId())
                        .userId(f.getFriend().getId())
                        .phone(f.getFriend().getPhone())
                        .farmLevel(f.getFriend().getFarmLevel())
                        .status("accepted")
                        .incoming(false)
                        .build()));

        friendshipRepository.findAllByFriend_IdAndStatus(userId, FriendshipStatus.ACCEPTED)
                .forEach(f -> result.add(FriendInfoResponse.builder()
                        .friendshipId(f.getId())
                        .userId(f.getUser().getId())
                        .phone(f.getUser().getPhone())
                        .farmLevel(f.getUser().getFarmLevel())
                        .status("accepted")
                        .incoming(true)
                        .build()));

        friendshipRepository.findAllByFriend_IdAndStatus(userId, FriendshipStatus.PENDING)
                .forEach(f -> result.add(FriendInfoResponse.builder()
                        .friendshipId(f.getId())
                        .userId(f.getUser().getId())
                        .phone(f.getUser().getPhone())
                        .farmLevel(f.getUser().getFarmLevel())
                        .status("pending")
                        .incoming(true)
                        .build()));

        return result;
    }

    public boolean areFriends(Long userId, Long friendId) {
        boolean a = friendshipRepository.findByUser_IdAndFriend_Id(userId, friendId)
                .filter(f -> f.getStatus() == FriendshipStatus.ACCEPTED).isPresent();
        boolean b = friendshipRepository.findByUser_IdAndFriend_Id(friendId, userId)
                .filter(f -> f.getStatus() == FriendshipStatus.ACCEPTED).isPresent();
        return a || b;
    }
}
