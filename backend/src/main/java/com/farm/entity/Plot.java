package com.farm.entity;

import com.farm.entity.enums.CropQuality;
import com.farm.entity.enums.PlotStatus;
import com.farm.entity.enums.SoilType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "plots",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_user_plot", columnNames = {"user_id", "plot_index"})
        }
)
public class Plot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "plot_index", nullable = false)
    private Integer plotIndex;

    @Builder.Default
    @Column(name = "unlocked", nullable = false)
    private Boolean unlocked = Boolean.FALSE;

    @Builder.Default
    @Column(name = "soil_type", nullable = false, length = 10)
    private SoilType soilType = SoilType.YELLOW;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "crop_config_id")
    private CropConfig cropConfig;

    @Builder.Default
    @Column(name = "crop_quality", nullable = false, length = 10)
    private CropQuality cropQuality = CropQuality.NORMAL;

    @Column(name = "planted_at")
    private LocalDateTime plantedAt;

    @Column(name = "last_watered_at")
    private LocalDateTime lastWateredAt;

    @Builder.Default
    @Column(name = "water_count", nullable = false)
    private Integer waterCount = 0;

    @Builder.Default
    @Column(name = "status", nullable = false, length = 20)
    private PlotStatus status = PlotStatus.EMPTY;
}

