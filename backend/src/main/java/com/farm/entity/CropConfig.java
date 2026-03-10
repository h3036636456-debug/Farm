package com.farm.entity;

import com.farm.entity.enums.CropType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "crop_configs")
public class CropConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Builder.Default
    @Column(name = "level_required", nullable = false)
    private Integer levelRequired = 1;

    @Column(name = "base_mature_minutes", nullable = false)
    private Integer baseMatureMinutes;

    @Column(name = "seed_cost", nullable = false)
    private Integer seedCost;

    @Column(name = "harvest_exp", nullable = false)
    private Integer harvestExp;

    @Column(name = "harvest_coins", nullable = false)
    private Integer harvestCoins;

    @Column(name = "crop_type", length = 20)
    private CropType cropType;
}

