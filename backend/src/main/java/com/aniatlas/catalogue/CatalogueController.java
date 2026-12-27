package com.aniatlas.catalogue;

import com.aniatlas.catalogue.CatalogueDtos.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogueController {

    private final CatalogueService catalogueService;

    public CatalogueController(CatalogueService catalogueService) {
        this.catalogueService = catalogueService;
    }

    @GetMapping("/titles")
    public PageResponse<TitleSummaryDto> searchTitles(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) List<String> genre,
            @RequestParam(required = false) List<String> tag,
            @RequestParam(required = false) List<TitleFormat> format,
            @RequestParam(required = false) List<TitleStatus> status,
            @RequestParam(required = false) Integer yearFrom,
            @RequestParam(required = false) Integer yearTo,
            @RequestParam(required = false) String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return catalogueService.searchTitles(q, genre, tag, format, status, yearFrom, yearTo, sort, page, size);
    }

    @GetMapping("/titles/discover")
    public DiscoverDto discover() {
        return catalogueService.getDiscoverShelves();
    }

    @GetMapping("/titles/{id}")
    public TitleDetailDto getTitle(@PathVariable Long id, Authentication auth) {
        boolean isMod = auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MODERATOR"));
        return catalogueService.getTitleDetail(id, isMod);
    }

    @GetMapping("/titles/compare")
    public List<CompareTitleDto> compare(@RequestParam List<Long> ids) {
        return catalogueService.compareTitles(ids);
    }

    @GetMapping("/genres")
    public List<GenreDto> listGenres() {
        return catalogueService.listGenres();
    }

    @GetMapping("/tags")
    public List<TagDto> listTags() {
        return catalogueService.listTags();
    }

    @PostMapping("/genres")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MODERATOR')")
    public GenreDto createGenre(@Valid @RequestBody ReferenceCreateRequest req) {
        return catalogueService.createGenre(req);
    }

    @DeleteMapping("/genres/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('MODERATOR')")
    public void deleteGenre(@PathVariable Integer id) {
        catalogueService.deleteGenre(id);
    }

    @PostMapping("/tags")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('MODERATOR')")
    public TagDto createTag(@Valid @RequestBody ReferenceCreateRequest req) {
        return catalogueService.createTag(req);
    }

    @DeleteMapping("/tags/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('MODERATOR')")
    public void deleteTag(@PathVariable Integer id) {
        catalogueService.deleteTag(id);
    }

    @PutMapping("/titles/{id}")
    @PreAuthorize("hasRole('MODERATOR')")
    public TitleDetailDto updateTitle(@PathVariable Long id, @Valid @RequestBody TitleUpdateRequest req) {
        return catalogueService.updateTitle(id, req);
    }

    @DeleteMapping("/titles/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('MODERATOR')")
    public void deleteTitle(@PathVariable Long id) {
        catalogueService.deleteTitle(id);
    }
}
