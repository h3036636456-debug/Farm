package com.farm.repository;

import com.farm.entity.Friendship;
import com.farm.entity.enums.FriendshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    Optional<Friendship> findByUser_IdAndFriend_Id(Long userId, Long friendId);

    List<Friendship> findAllByUser_IdAndStatus(Long userId, FriendshipStatus status);

    List<Friendship> findAllByFriend_IdAndStatus(Long friendId, FriendshipStatus status);
}

