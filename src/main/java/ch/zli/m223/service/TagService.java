package ch.zli.m223.service;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import ch.zli.m223.model.Entry;
import ch.zli.m223.model.Tag;
import ch.zli.m223.repository.TagRepository;

@ApplicationScoped
public class TagService {
    @Inject
    private TagRepository tagRepository;

    public List<Tag> findAll() {
        return tagRepository.listAll();
    }

    public Tag findById(Long id) {
        return tagRepository.findByIdOptional(id)
                .orElseThrow(NotFoundException::new);
    }

    @Transactional
    public Tag create(Tag tag) {
        tagRepository.persist(tag);
        return tag;
    }

    @Transactional
    public Tag updateById(Long id, Tag tag) {
        Tag existing = tagRepository.findByIdOptional(id)
                .orElseThrow(NotFoundException::new);
        existing.setTagName(tag.getTagName());
        return existing;
    }

    @Transactional
    public void deleteById(Long id) {
        Tag existing = tagRepository.findByIdOptional(id)
                .orElseThrow(NotFoundException::new);
        for (Entry entry : existing.getEntries()) {
            entry.getTags().remove(existing);
        }
        tagRepository.delete(existing);
    }
}
