package ch.zli.m223.service;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import ch.zli.m223.model.Category;
import ch.zli.m223.model.Entry;
import ch.zli.m223.repository.CategoryRepository;

@ApplicationScoped
public class CategoryService {
    @Inject
    private CategoryRepository categoryRepository;

    public List<Category> findAll() {
        return categoryRepository.listAll();
    }

    public Category findById(Long id) {
        return categoryRepository.findByIdOptional(id)
                .orElseThrow(NotFoundException::new);
    }

    @Transactional
    public Category create(Category category) {
        categoryRepository.persist(category);
        return category;
    }

    @Transactional
    public Category updateById(Long id, Category category) {
        Category existing = categoryRepository.findByIdOptional(id)
                .orElseThrow(NotFoundException::new);
        existing.setCategoryName(category.getCategoryName());
        return existing;
    }

    @Transactional
    public void deleteById(Long id) {
        Category existing = categoryRepository.findByIdOptional(id)
                .orElseThrow(NotFoundException::new);
        for (Entry entry : existing.getEntries()) {
            entry.setCategory(null);
        }
        categoryRepository.delete(existing);
    }
}
