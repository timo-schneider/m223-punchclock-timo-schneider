package ch.zli.m223.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashSet;
import java.util.Set;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import ch.zli.m223.model.ApplicationUser;
import ch.zli.m223.model.Category;
import ch.zli.m223.model.Entry;
import ch.zli.m223.model.Tag;
import ch.zli.m223.model.ApplicationUser.Role;
import ch.zli.m223.repository.ApplicationUserRepository;
import ch.zli.m223.repository.CategoryRepository;
import ch.zli.m223.repository.EntryRepository;
import ch.zli.m223.repository.TagRepository;
import io.quarkus.elytron.security.common.BcryptUtil;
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

  @Inject
  ApplicationUserRepository applicationUserRepository;

  @ConfigProperty(name = "library.demo.enabled", defaultValue = "false")
  boolean enabled;

  private static final String DEMO_PASSWORD = "Test1234";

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

    ApplicationUser applicationUserNormal1 = persistApplicationUser("test", "normal1", "test.normal1@example.com",
        DEMO_PASSWORD, Role.StandartUser);
    ApplicationUser applicationUserNormal2 = persistApplicationUser("test", "normal2", "test.normal2@example.com",
        DEMO_PASSWORD, Role.StandartUser);
    ApplicationUser applicationUserNormal3 = persistApplicationUser("test", "normal3", "test.normal3@example.com",
        DEMO_PASSWORD, Role.StandartUser);
    ApplicationUser applicationUserNormal4 = persistApplicationUser("test", "normal4", "test.normal4@example.com",
        DEMO_PASSWORD, Role.StandartUser);
    ApplicationUser applicationUserAdmin1 = persistApplicationUser("test", "admin1", "test.admin1@example.com",
        DEMO_PASSWORD, Role.Admin);
    ApplicationUser applicationUserAdmin2 = persistApplicationUser("test", "admin2", "test.admin2@example.com",
        DEMO_PASSWORD, Role.Admin);

    LocalDate today = LocalDate.now();
    persistEntry(applicationUserNormal1, today.minusDays(3), 8, 30, 12, 0, categoryA, Set.of(tag1, tag2));
    persistEntry(applicationUserNormal2, today.minusDays(3), 13, 0, 17, 15, categoryA, Set.of(tag3));
    persistEntry(applicationUserNormal3, today.minusDays(2), 8, 45, 11, 30, categoryB, Set.of(tag1));
    persistEntry(applicationUserNormal4, today.minusDays(2), 12, 30, 16, 0, categoryC, Set.of(tag3, tag4, tag2));
    persistEntry(applicationUserNormal1, today.minusDays(1), 9, 0, 17, 0, categoryC, Set.of(tag1, tag2));
    persistEntry(applicationUserNormal2, today, 8, 15, 10, 45, categoryB, Set.of(tag4));
    persistEntry(applicationUserNormal3, today.minusDays(5), 9, 0, 12, 0, categoryA, Set.of(tag2));
    persistEntry(applicationUserNormal3, today.minusDays(1), 13, 0, 15, 30, categoryB, Set.of(tag3));
    persistEntry(applicationUserNormal4, today.minusDays(4), 8, 0, 16, 30, categoryC, Set.of(tag1, tag4));
    persistEntry(applicationUserNormal4, today, 13, 0, 16, 0, categoryA, Set.of(tag2, tag3));
    persistEntry(applicationUserNormal1, today.minusDays(4), 13, 15, 16, 45, categoryB, Set.of(tag3));
    persistEntry(applicationUserNormal2, today.minusDays(6), 8, 30, 15, 0, categoryC, Set.of(tag1, tag2));
    persistEntry(applicationUserAdmin1, today.minusDays(4), 10, 0, 14, 0, categoryB, Set.of(tag2));
    persistEntry(applicationUserAdmin1, today.minusDays(1), 8, 30, 12, 0, categoryA, Set.of(tag3));
    persistEntry(applicationUserAdmin1, today, 13, 30, 17, 0, categoryC, Set.of(tag1));
    persistEntry(applicationUserAdmin2, today.minusDays(5), 8, 0, 16, 0, categoryC, Set.of(tag1, tag2));
    persistEntry(applicationUserAdmin2, today.minusDays(2), 13, 30, 17, 0, categoryA, Set.of(tag4));
    persistEntry(applicationUserAdmin2, today.minusDays(1), 8, 15, 11, 0, categoryB, Set.of(tag2, tag3));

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

  private ApplicationUser persistApplicationUser(String firstname, String lastName, String email, String rawPassword,
      Role role) {
    ApplicationUser applicationUser = new ApplicationUser();
    applicationUser.setFirstName(firstname);
    applicationUser.setLastName(lastName);
    applicationUser.setEmail(email);
    applicationUser.setPasswordHash(BcryptUtil.bcryptHash(rawPassword));
    applicationUser.setRole(role);
    applicationUser.setLastSignInTime(LocalDateTime.now());
    applicationUserRepository.persist(applicationUser);
    return applicationUser;
  }

  private void persistEntry(ApplicationUser user, LocalDate date, int inHour, int inMinute, int outHour, int outMinute,
      Category category, Set<Tag> tags) {
    Entry entry = new Entry();
    entry.setApplicationUser(user);
    entry.setCheckIn(LocalDateTime.of(date, LocalTime.of(inHour, inMinute)));
    entry.setCheckOut(LocalDateTime.of(date, LocalTime.of(outHour, outMinute)));
    entry.setCategory(category);
    entry.setTags(new LinkedHashSet<>(tags));
    entryRepository.persist(entry);
  }
}
