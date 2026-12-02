package ps.qaryati.community;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/villages/{villageId}/community")
@RequiredArgsConstructor
public class CommunityController {

    private final CommunityService community;

    @GetMapping
    public List<CommunityService.Item> list(@PathVariable Long villageId,
                                            @RequestParam(required = false) String category) {
        Category filter = null;
        if (category != null) {
            try {
                filter = Category.valueOf(category);
            } catch (IllegalArgumentException ex) {
                throw new org.springframework.web.server.ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Category must be AGRICULTURE, ECONOMY or FACILITY");
            }
        }
        return community.list(villageId, filter);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommunityService.Item add(@PathVariable Long villageId, @Valid @RequestBody CreateItem request) {
        return community.add(villageId, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public org.springframework.http.ProblemDetail invalidBody() {
        return org.springframework.http.ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Request body must be valid JSON with a supported category");
    }

    public enum Category {
        AGRICULTURE, ECONOMY, FACILITY
    }

    public record CreateItem(@NotNull Category category,
                             @NotBlank @Size(max = 255) String name,
                             @Size(max = 1000) String description,
                             @Positive Long sourceId) {}
}
