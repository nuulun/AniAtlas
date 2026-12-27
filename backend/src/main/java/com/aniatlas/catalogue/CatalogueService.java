package com.aniatlas.catalogue;

import com.aniatlas.catalogue.CatalogueDtos.*;
import com.aniatlas.common.ApiException;
import com.aniatlas.common.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CatalogueService {

    private final TitleRepository titleRepository;
    private final CatalogueSearchRepository searchRepository;
    private final GenreRepository genreRepository;
    private final TagRepository tagRepository;

    public CatalogueService(
            TitleRepository titleRepository,
            CatalogueSearchRepository searchRepository,
            GenreRepository genreRepository,
            TagRepository tagRepository
    ) {
        this.titleRepository = titleRepository;
        this.searchRepository = searchRepository;
        this.genreRepository = genreRepository;
        this.tagRepository = tagRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<TitleSummaryDto> searchTitles(
            String q,
            List<String> genres,
            List<String> tags,
            List<TitleFormat> formats,
            List<TitleStatus> statuses,
            Integer yearFrom,
            Integer yearTo,
            String sort,
            int page,
            int size
    ) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(50, Math.max(1, size));

        var criteria = new CatalogueSearchRepository.SearchCriteria(
                q, genres, tags, formats, statuses, yearFrom, yearTo, sort, safePage, safeSize
        );
        var result = searchRepository.searchApprovedTitles(criteria);
        List<TitleSummaryDto> items = hydrateOrderedSummaries(result.titleIds());
        int totalPages = (int) Math.ceil((double) result.totalElements() / safeSize);

        return new PageResponse<>(items, safePage, safeSize, result.totalElements(), totalPages);
    }

    @Transactional(readOnly = true)
    public DiscoverDto getDiscoverShelves() {
        List<TitleSummaryDto> topRated = searchTitles(null, null, null, null, null, null, null, "rating", 0, 8).content();
        List<TitleSummaryDto> hiddenGems = searchTitles(null, null, null, null, null, null, null, "hidden", 0, 8).content();
        List<TitleSummaryDto> recentlyAdded = searchTitles(null, null, null, null, null, null, null, "added", 0, 8).content();
        return new DiscoverDto(topRated, hiddenGems, recentlyAdded, listGenres());
    }

    @Transactional(readOnly = true)
    public TitleDetailDto getTitleDetail(Long id, boolean includeUnapproved) {
        Title title = titleRepository.findDetailById(id)
                .orElseThrow(() -> ApiException.notFound("Title not found: " + id));
        if (!includeUnapproved && title.getModerationStatus() != ModerationStatus.APPROVED) {
            throw ApiException.notFound("Title not found: " + id);
        }
        return toDetailDto(title);
    }

    @Transactional(readOnly = true)
    public List<CompareTitleDto> compareTitles(List<Long> ids) {
        if (ids == null || ids.size() < 2 || ids.size() > 3) {
            throw ApiException.badRequest("Comparison requires between 2 and 3 title IDs");
        }
        List<Long> uniqueIds = ids.stream().distinct().toList();
        Map<Long, Title> byId = titleRepository.findAllWithMetadataByIdIn(uniqueIds).stream()
                .filter(t -> t.getModerationStatus() == ModerationStatus.APPROVED)
                .collect(Collectors.toMap(Title::getId, Function.identity()));

        List<CompareTitleDto> out = new ArrayList<>();
        for (Long id : uniqueIds) {
            Title t = byId.get(id);
            if (t == null) {
                throw ApiException.notFound("Approved title not found: " + id);
            }
            int epCount = t.getSeasons().stream().mapToInt(s -> s.getEpisodes().size()).sum();
            int totalSec = t.getSeasons().stream()
                    .flatMap(s -> s.getEpisodes().stream())
                    .mapToInt(Episode::getDurationSec)
                    .sum();
            out.add(new CompareTitleDto(
                    t.getId(), t.getName(), t.getPosterUrl(), t.getFormat(), t.getStatus(),
                    t.getReleaseYear(), t.getAvgRating(), t.getRatingCount(),
                    t.getSeasons().size(), epCount, totalSec,
                    t.getAuthors().stream().map(Author::getName).sorted().toList(),
                    t.getGenres().stream().map(Genre::getName).sorted().toList(),
                    t.getTags().stream().map(Tag::getName).sorted().toList()
            ));
        }
        return out;
    }

    @Cacheable(CacheConfig.REFERENCE_DATA_CACHE)
    @Transactional(readOnly = true)
    public List<GenreDto> listGenres() {
        return genreRepository.findAllByOrderByNameAsc().stream().map(GenreDto::from).toList();
    }

    @Cacheable(CacheConfig.REFERENCE_DATA_CACHE)
    @Transactional(readOnly = true)
    public List<TagDto> listTags() {
        return tagRepository.findAllByOrderByNameAsc().stream().map(TagDto::from).toList();
    }

    @CacheEvict(value = CacheConfig.REFERENCE_DATA_CACHE, allEntries = true)
    @Transactional
    public GenreDto createGenre(ReferenceCreateRequest req) {
        String slug = toSlug(req.slug() != null && !req.slug().isBlank() ? req.slug() : req.name());
        if (genreRepository.existsBySlugIgnoreCase(slug)) {
            throw ApiException.conflict("Genre already exists: " + slug);
        }
        return GenreDto.from(genreRepository.save(new Genre(req.name().trim(), slug)));
    }

    @CacheEvict(value = CacheConfig.REFERENCE_DATA_CACHE, allEntries = true)
    @Transactional
    public void deleteGenre(Integer id) {
        if (!genreRepository.existsById(id)) {
            throw ApiException.notFound("Genre not found: " + id);
        }
        genreRepository.deleteById(id);
    }

    @CacheEvict(value = CacheConfig.REFERENCE_DATA_CACHE, allEntries = true)
    @Transactional
    public TagDto createTag(ReferenceCreateRequest req) {
        String slug = toSlug(req.slug() != null && !req.slug().isBlank() ? req.slug() : req.name());
        if (tagRepository.existsBySlugIgnoreCase(slug)) {
            throw ApiException.conflict("Tag already exists: " + slug);
        }
        return TagDto.from(tagRepository.save(new Tag(req.name().trim(), slug)));
    }

    @CacheEvict(value = CacheConfig.REFERENCE_DATA_CACHE, allEntries = true)
    @Transactional
    public void deleteTag(Integer id) {
        if (!tagRepository.existsById(id)) {
            throw ApiException.notFound("Tag not found: " + id);
        }
        tagRepository.deleteById(id);
    }

    @Transactional
    public TitleDetailDto updateTitle(Long id, TitleUpdateRequest req) {
        Title title = titleRepository.findDetailById(id)
                .orElseThrow(() -> ApiException.notFound("Title not found: " + id));
        title.setName(req.name().trim());
        title.setDescription(req.description());
        title.setFormat(req.format());
        title.setStatus(req.status());
        title.setReleaseYear(req.releaseYear());
        if (req.genreSlugs() != null) {
            title.setGenres(new LinkedHashSet<>(genreRepository.findBySlugIn(req.genreSlugs())));
        }
        if (req.tagSlugs() != null) {
            title.setTags(new LinkedHashSet<>(tagRepository.findBySlugIn(req.tagSlugs())));
        }
        title.setUpdatedAt(Instant.now());
        return toDetailDto(titleRepository.save(title));
    }

    @Transactional
    public void deleteTitle(Long id) {
        if (!titleRepository.existsById(id)) {
            throw ApiException.notFound("Title not found: " + id);
        }
        titleRepository.deleteById(id);
    }

    public List<TitleSummaryDto> hydrateOrderedSummaries(List<Long> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        Map<Long, Title> byId = titleRepository.findAllWithMetadataByIdIn(ids).stream()
                .collect(Collectors.toMap(Title::getId, Function.identity()));
        List<TitleSummaryDto> result = new ArrayList<>(ids.size());
        for (Long id : ids) {
            Title t = byId.get(id);
            if (t != null) {
                result.add(toSummaryDto(t));
            }
        }
        return result;
    }

    public TitleSummaryDto toSummaryDto(Title t) {
        int epCount = t.getSeasons().stream().mapToInt(s -> s.getEpisodes().size()).sum();
        int totalSec = t.getSeasons().stream()
                .flatMap(s -> s.getEpisodes().stream())
                .mapToInt(Episode::getDurationSec)
                .sum();
        return new TitleSummaryDto(
                t.getId(), t.getName(), t.getDescription(), t.getPosterUrl(),
                t.getFormat(), t.getStatus(), t.getReleaseYear(), t.getSourceType(),
                t.getModerationStatus(), t.isSubmittedAsAuthor(),
                t.getAvgRating(), t.getRatingCount(), epCount, totalSec,
                t.getAuthors().stream().map(Author::getName).sorted().toList(),
                t.getGenres().stream().map(GenreDto::from).sorted(Comparator.comparing(GenreDto::name)).toList(),
                t.getTags().stream().map(TagDto::from).sorted(Comparator.comparing(TagDto::name)).toList(),
                t.getCreatedAt()
        );
    }

    public TitleDetailDto toDetailDto(Title t) {
        List<SeasonDto> seasons = t.getSeasons().stream().map(SeasonDto::from).toList();
        int epCount = seasons.stream().mapToInt(s -> s.episodes().size()).sum();
        int totalSec = seasons.stream()
                .flatMap(s -> s.episodes().stream())
                .mapToInt(EpisodeDto::durationSec)
                .sum();
        return new TitleDetailDto(
                t.getId(), t.getName(), t.getDescription(), t.getPosterUrl(),
                t.getFormat(), t.getStatus(), t.getReleaseYear(), t.getSourceType(),
                t.getSourcePlaylistId(), t.getSourceVideoId(),
                t.getModerationStatus(), t.isSubmittedAsAuthor(),
                t.getAvgRating(), t.getRatingCount(), epCount, totalSec,
                t.getAuthors().stream().map(AuthorDto::from).sorted(Comparator.comparing(AuthorDto::name)).toList(),
                t.getGenres().stream().map(GenreDto::from).sorted(Comparator.comparing(GenreDto::name)).toList(),
                t.getTags().stream().map(TagDto::from).sorted(Comparator.comparing(TagDto::name)).toList(),
                seasons,
                t.getCreatedAt()
        );
    }

    public static String toSlug(String raw) {
        return raw.trim().toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9\\p{IsCyrillic}]+", "-")
                .replaceAll("^-+|-+$", "");
    }
}
