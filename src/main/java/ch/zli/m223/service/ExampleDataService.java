package ch.zli.m223.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashSet;
import java.util.Set;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import ch.zli.m223.model.Category;
import ch.zli.m223.model.Entry;
import ch.zli.m223.model.Tag;
import ch.zli.m223.repository.CategoryRepository;
import ch.zli.m223.repository.EntryRepository;
import ch.zli.m223.repository.TagRepository;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class ExampleDataService {
  @Inject
  EntryRepository entryRepository;

  @Inject
  CategoryRepository categoryRepository;

  @Inject
  TagRepository tagRepository;

  @ConfigProperty(name = "library.demo.enabled", defaultValue = "false")
  boolean enabled;

  void start(@Observes StartupEvent event) {
    if (enabled) {
      seed();
    }
  }

  @Transactional
  public void seed() {
    System.out.println("Seed start");

    if (entryRepository.count() > 0 || categoryRepository.count() > 0 || tagRepository.count() > 0) {
      System.out.println("Database didn't reset, skipping seed");
      return;
    }

    Category categoryA = persistCategory("Category A");
    Category categoryB = persistCategory("Category B");
    Category categoryC = persistCategory("Category C");

    Tag tag1 = persistTag("Tag 1");
    Tag tag2 = persistTag("Tag 2");
    Tag tag3 = persistTag("Tag 3");
    Tag tag4 = persistTag("Tag 3");

    LocalDate today = LocalDate.now();
    persistEntry(today.minusDays(3), 8, 30, 12, 0, categoryA, Set.of(tag1, tag2));
    persistEntry(today.minusDays(3), 13, 0, 17, 15, categoryA, Set.of(tag3));
    persistEntry(today.minusDays(2), 8, 45, 11, 30, categoryB, Set.of(tag1));
    persistEntry(today.minusDays(2), 12, 30, 16, 0, categoryC, Set.of(tag3, tag4, tag2));
    persistEntry(today.minusDays(1), 9, 0, 17, 0, categoryC, Set.of(tag1, tag2));
    persistEntry(today, 8, 15, 10, 45, categoryB, Set.of(tag4));

    System.out.println("Seed end");
  }

  private Category persistCategory(String name) {
    Category category = new Category();
    category.setCategoryName(name);
    categoryRepository.persist(category);
    return category;
  }

  private Tag persistTag(String name) {
    Tag tag = new Tag();
    tag.setTagName(name);
    tagRepository.persist(tag);
    return tag;
  }

  private void persistEntry(LocalDate date, int inHour, int inMinute, int outHour, int outMinute,
      Category category, Set<Tag> tags) {
    Entry entry = new Entry();
    entry.setCheckIn(LocalDateTime.of(date, LocalTime.of(inHour, inMinute)));
    entry.setCheckOut(LocalDateTime.of(date, LocalTime.of(outHour, outMinute)));
    entry.setCategory(category);
    entry.setTags(new LinkedHashSet<>(tags));
    entryRepository.persist(entry);
  }
}
