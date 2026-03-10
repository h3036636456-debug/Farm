package com.farm.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.Table;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "farm_level_configs")
public class FarmLevelConfig {

    @Id
    @Column(name = "level", nullable = false)
    private Integer level;

    @Column(name = "exp_required", nullable = false)
    private Long expRequired;

    @Column(name = "plots_unlocked")
    private Integer plotsUnlocked;

    @Builder.Default
    @Column(name = "unlock_tillage_black", nullable = false)
    private Boolean unlockTillageBlack = Boolean.FALSE;

    @Builder.Default
    @Column(name = "unlock_tillage_red", nullable = false)
    private Boolean unlockTillageRed = Boolean.FALSE;

    @Lob
    @Column(name = "unlocked_crops")
    private String unlockedCrops;
}

