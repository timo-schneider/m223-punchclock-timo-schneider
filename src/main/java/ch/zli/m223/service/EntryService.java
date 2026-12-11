package ch.zli.m223.service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import ch.zli.m223.model.Category;
import ch.zli.m223.model.Entry;
import ch.zli.m223.model.Tag;
import ch.zli.m223.repository.ApplicationUserRepository;
import ch.zli.m223.repository.CategoryRepository;
import ch.zli.m223.repository.EntryRepository;
import ch.zli.m223.repository.TagRepository;

@ApplicationScoped
public class EntryService {
    @Inject
    private EntryRepository entryRepository;

    @Inject
    private CategoryRepository categoryRepository;

    @Inject
    private TagRepository tagRepository;

    @Inject
    TimeSummaryService timeSummaryService;

    @Inject
    ApplicationUserRepository applicationUserRepository;

    @Transactional
    public Entry createEntry(Entry entry, Long userId) {
        entry.setCategory(resolveCategory(entry.getCategory()));
        entry.setTags(resolveTags(entry.getTags()));
        entry.setApplicationUser(applicationUserRepository.findById(userId));
        entryRepository.persist(entry);
        return entry;
    }

    public List<Entry> findAll() {
        return entryRepository.listAll();
    }

    public Entry findById(Long id) {
        return entryRepository.findByIdOptional(id)
                .orElseThrow(NotFoundException::new);
    }

    @Transactional
    public Entry updateById(Long id, Entry entry) {
        Entry existing = entryRepository.findByIdOptional(id)
                .orElseThrow(NotFoundException::new);

        existing.setCheckIn(entry.getCheckIn());
        existing.setCheckOut(entry.getCheckOut());
        existing.setCategory(resolveCategory(entry.getCategory()));
        existing.setTags(resolveTags(entry.getTags()));
        return existing;
    }

    @Transactional
    public void deleteById(Long id) {
        entryRepository.deleteById(id);
    }

    public Map<String, String> getTimeSummaries() {
        List<Entry> entries = entryRepository.listAll();
        return timeSummaryService.calculateSummaryPerDay(entries);
    }

    private Category resolveCategory(Category category) {
        if (category == null || category.getId() == null) {
            return null;
        }
        return categoryRepository.findByIdOptional(category.getId())
                .orElseThrow(NotFoundException::new);
    }

    private Set<Tag> resolveTags(Set<Tag> tags) {
        Set<Tag> resolved = new LinkedHashSet<>();
        if (tags == null) {
            return resolved;
        }
        for (Tag tag : tags) {
            if (tag.getId() == null) {
                throw new NotFoundException("Tag id is required");
            }
            resolved.add(tagRepository.findByIdOptional(tag.getId())
                    .orElseThrow(NotFoundException::new));
        }
        return resolved;
    }
}
