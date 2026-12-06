package ps.qaryati.population.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "source")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Source {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String url;

    @Column(name = "source_type", length = 50)
    private String sourceType;

    @Column(length = 255)
    private String author;

    @Column(name = "publication_year")
    private Integer publicationYear;

    @Column(name = "confidence_level", nullable = false, length = 20)
    @Builder.Default
    private String confidenceLevel = "MEDIUM";

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = Instant.now();
    }
}