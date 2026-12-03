package ps.qaryati.shared.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.ConnectionCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.transaction.annotation.Transactional;
import ps.qaryati.village.domain.Village;
import ps.qaryati.village.domain.VillageStatus;
import ps.qaryati.village.repository.VillageRepository;

import java.math.BigDecimal;

/**
 * Seeds the database with sample villages on startup.
 * Adds the base locations to an empty database and fills unmatched sample details.
 */
@Component
@RequiredArgsConstructor
@Slf4j
@Profile("!test")
public class DataSeeder implements CommandLineRunner {

    private final VillageRepository villageRepository;
    private final JdbcTemplate jdbc;

    @Override
    @Transactional
    public void run(String... args) {
        jdbc.execute("SELECT pg_advisory_xact_lock(81049321)");
        seedSampleVillages();
        importSeed("seed/battir-community.sql");
        importSeed("seed/city-details.sql");
    }

    private void importSeed(String path) {
        jdbc.execute((ConnectionCallback<Void>) connection -> {
            ScriptUtils.executeSqlScript(connection,
                    new org.springframework.core.io.support.EncodedResource(
                            new ClassPathResource(path), java.nio.charset.StandardCharsets.UTF_8));
            return null;
        });
    }

    private void seedSampleVillages() {
        if (villageRepository.count() > 0) {
            log.info("Data seeding skipped ({} villages already exist)", villageRepository.count());
            return;
        }

        log.info("Seeding initial village data...");

        createVillage("نابلس", "Nablus", "Nablus",
                new BigDecimal("32.2211"), new BigDecimal("35.2544"),
                550, new BigDecimal("110.0"),
                "Nablus is a city in the northern West Bank, one of the oldest cities in the world.");

        createVillage("رام الله", "Ramallah", "Ramallah",
                new BigDecimal("31.9038"), new BigDecimal("35.2034"),
                880, new BigDecimal("16.3"),
                "Ramallah is a Palestinian city in the central West Bank, serving as the administrative capital of the State of Palestine.");

        createVillage("الخليل", "Hebron", "Hebron",
                new BigDecimal("31.5326"), new BigDecimal("35.0998"),
                930, new BigDecimal("42.0"),
                "Hebron is a Palestinian city in the southern West Bank, known for its historical and religious significance.");

        createVillage("بيت لحم", "Bethlehem", "Bethlehem",
                new BigDecimal("31.7054"), new BigDecimal("35.2024"),
                775, new BigDecimal("10.0"),
                "Bethlehem is a city in the central West Bank, significant to Christians as the birthplace of Jesus.");

        createVillage("أريحا", "Jericho", "Jericho",
                new BigDecimal("31.8667"), new BigDecimal("35.4500"),
                -250, new BigDecimal("45.0"),
                "Jericho is a city in the West Bank, considered the oldest continuously inhabited city in the world.");

        log.info("Seeding complete. Total villages: {}", villageRepository.count());
    }

    private void createVillage(String nameAr, String nameEn, String governorate,
                               BigDecimal lat, BigDecimal lng, int elevation,
                               BigDecimal area, String origin) {
        Village village = Village.builder()
                .currentNameAr(nameAr)
                .currentNameEn(nameEn)
                .governorate(governorate)
                .latitude(lat)
                .longitude(lng)
                .elevationM(elevation)
                .areaKm2(area)
                .nameOrigin(origin)
                .status(VillageStatus.PUBLISHED)
                .build();

        villageRepository.save(village);
    }
}