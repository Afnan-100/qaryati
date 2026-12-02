package ps.qaryati.history.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "village_history")
@Getter
@Setter
@NoArgsConstructor
public class VillageHistory {

    @Id
    @Column(name = "village_id")
    private Long villageId;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String overview;

    @Column(name = "source_id")
    private Long sourceId;
}