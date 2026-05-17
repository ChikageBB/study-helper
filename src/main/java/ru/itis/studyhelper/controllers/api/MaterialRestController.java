package ru.itis.studyhelper.controllers.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import ru.itis.studyhelper.dto.MaterialDto;
import ru.itis.studyhelper.dto.ReviewDto;
import ru.itis.studyhelper.dto.UserDto;
import ru.itis.studyhelper.dto.form.ReviewForm;
import ru.itis.studyhelper.service.MaterialService;
import ru.itis.studyhelper.service.ReviewService;
import ru.itis.studyhelper.service.UserService;

import java.nio.file.AccessDeniedException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/materials")
@Tag(name = "Materials", description = "REST API учебных материалов")
public class MaterialRestController {

    private final MaterialService materialService;
    private final ReviewService reviewService;
    private final UserService userService;

    @GetMapping
    @Operation(summary = "Список всех материалов")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список материалов успешно получен"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    public List<MaterialDto> list(@RequestParam(required = false) String q) {
        if (q != null && !q.isBlank()) {
            return materialService.search(q);
        }
        return materialService.getAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Материал по id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Материал найден"),
            @ApiResponse(responseCode = "400", description = "Материал не найден",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка сервера",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    public ResponseEntity<MaterialDto> findById(@PathVariable Long id) {
        return materialService.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new IllegalArgumentException("Материал не найден"));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить материал")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Материал удалён"),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "403", description = "Нет прав на удаление",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "400", description = "Материал не найден",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @AuthenticationPrincipal UserDetails principal) throws AccessDeniedException {
        MaterialDto material = materialService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Материал не найден"));

        UserDto user = userService.findByEmail(principal.getUsername()).orElseThrow();
        boolean isModerator = principal.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MODERATOR"));

        if (!material.getAuthorId().equals(user.getId()) && !isModerator) {
            throw new AccessDeniedException("Нет прав");
        }

        materialService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reviews")
    @Operation(summary = "Добавить отзыв (AJAX)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Отзыв создан"),
            @ApiResponse(responseCode = "400", description = "Невалидные данные (rating вне 1..5, отзыв уже существует, материал не найден)",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "401", description = "Не авторизован",
                    content = @Content(schema = @Schema(hidden = true))),
            @ApiResponse(responseCode = "403", description = "CSRF токен невалиден",
                    content = @Content(schema = @Schema(hidden = true)))
    })
    public ReviewDto addReview(@PathVariable Long id,
                               @Valid @RequestBody ReviewForm form,
                               @AuthenticationPrincipal UserDetails principal) {
        UserDto user = userService.findByEmail(principal.getUsername()).orElseThrow();
        return reviewService.addReview(id, user.getId(), form);
    }

    @GetMapping("/{id}/reviews")
    @Operation(summary = "Отзывы по материалу")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Список отзывов (может быть пустым)"),
            @ApiResponse(responseCode = "500", description = "Внутренняя ошибка")
    })
    public List<ReviewDto> reviews(@PathVariable Long id) {
        return reviewService.getByMaterial(id);
    }
}
