package ps.qaryati.population.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import ps.qaryati.population.domain.Source;
import ps.qaryati.population.repository.SourceRepository;
import ps.qaryati.shared.config.AuditContext;

@RestController
@RequestMapping("/api/v1/sources")
@RequiredArgsConstructor
public class SourceController {

    private final SourceRepository sources;
    private final AuditContext audit;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public RegisteredSource create(@Valid @RequestBody SourceRequest request) {
        audit.bindActor();
        Source source = sources.save(Source.builder()
                .title(request.title().strip())
                .url(request.url())
                .author(request.author())
                .publicationYear(request.publicationYear())
                .build());
        return new RegisteredSource(source.getId(), source.getTitle(), source.getUrl(),
                source.getAuthor(), source.getPublicationYear());
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public RegisteredSource get(@PathVariable Long id) {
        Source source = sources.findById(id)
                .orElseThrow(() -> new ps.qaryati.shared.exception.ResourceNotFoundException("Source", id));
        return new RegisteredSource(source.getId(), source.getTitle(), source.getUrl(),
                source.getAuthor(), source.getPublicationYear());
    }

    public record SourceRequest(@NotBlank @Size(max = 500) String title,
                                @Size(max = 2048) String url,
                                @Size(max = 255) String author,
                                @Min(1) Integer publicationYear) {}

    public record RegisteredSource(Long id, String title, String url, String author,
                                   Integer publicationYear) {}
}
