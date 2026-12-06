package ps.qaryati.population.domain;

import jakarta.persistence.*;
import lombok.*;
import ps.qaryati.village.domain.Village;

import java.time.Instant;

@Entity
@Table(name = "population_record")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PopulationRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "village_id", nullable = false)
    private Village village;

    @Column(nullable = false)
    private Long population;

    @Column(name = "reference_year", nullable = false)
    private Integer referenceYear;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_id")
    private Source source;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(nullable = false)
    @Builder.Default
    private Boolean verified = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = Instant.now();
    }
}