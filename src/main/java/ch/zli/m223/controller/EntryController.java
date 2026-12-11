package ch.zli.m223.controller;

import java.util.List;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import ch.zli.m223.model.Category;
import ch.zli.m223.model.Entry;
import ch.zli.m223.dto.CategoryDto;
import ch.zli.m223.dto.EntryDetailDto;
import ch.zli.m223.dto.EntryDto;
import ch.zli.m223.dto.TagDto;
import ch.zli.m223.service.EntryService;

@Path("/entries")
@Tag(name = "Entries", description = "Handling of entries")
public class EntryController {

    @Inject
    EntryService entryService;

    @Inject
    JsonWebToken jwt;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Index all Entries.", description = "Returns a list of all entries.")
    public List<EntryDto> index() {
        return entryService.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @GET
    @Path("/detail")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Index all Entries with full details.", description = "Returns a list of all entries with full details.")
    public List<EntryDetailDto> indexDetails() {
        return entryService.findAll().stream()
                .map(this::toDetailDto)
                .toList();
    }

    @GET
    @Path("/detail/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Get an Entry with full details.", description = "Returns a single entry with full details by its ID.")
    public EntryDetailDto detailById(@PathParam("id") Long id) {
        return toDetailDto(entryService.findById(id));
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed({ "StandartUser", "Admin" })
    @Operation(summary = "Creates a new entry.", description = "Creates a new entry and returns the newly added entry.")
    public EntryDto create(@Valid EntryDto dto) {
        return toDto(entryService.createEntry(toEntity(dto), Long.valueOf(jwt.getSubject())));
    }

    @PUT
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Updates a existing entry.", description = "Updates a existing entry and returns the newly updated entry.")
    public EntryDto update(@PathParam("id") Long id, @Valid EntryDto dto) {
        return toDto(entryService.updateById(id, toEntity(dto)));
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Delete an entry", description = "Deletes a existing entry by its ID.")
    public void delete(@PathParam("id") Long id) {
        entryService.deleteById(id);
    }

    public Entry toEntity(EntryDto dto) {
        Entry entry = new Entry();
        entry.setCheckIn(dto.getCheckIn());
        entry.setCheckOut(dto.getCheckOut());
        if (dto.getCategoryId() != null) {
            Category category = new Category();
            category.setId(dto.getCategoryId());
            entry.setCategory(category);
        }
        if (dto.getTagIds() != null) {
            for (Long tagId : dto.getTagIds()) {
                ch.zli.m223.model.Tag tag = new ch.zli.m223.model.Tag();
                tag.setId(tagId);
                entry.getTags().add(tag);
            }
        }
        return entry;
    }

    public EntryDto toDto(Entry entry) {
        EntryDto dto = new EntryDto();
        dto.setId(entry.getId());
        dto.setCheckIn(entry.getCheckIn());
        dto.setCheckOut(entry.getCheckOut());
        if (entry.getCategory() != null) {
            dto.setCategoryId(entry.getCategory().getId());
        }
        for (ch.zli.m223.model.Tag tag : entry.getTags()) {
            dto.getTagIds().add(tag.getId());
        }
        return dto;
    }

    public EntryDetailDto toDetailDto(Entry entry) {
        EntryDetailDto dto = new EntryDetailDto();
        dto.setId(entry.getId());
        dto.setCheckIn(entry.getCheckIn());
        dto.setCheckOut(entry.getCheckOut());
        if (entry.getCategory() != null) {
            CategoryDto categoryDto = new CategoryDto();
            categoryDto.setId(entry.getCategory().getId());
            categoryDto.setCategoryName(entry.getCategory().getCategoryName());
            dto.setCategory(categoryDto);
        }
        for (ch.zli.m223.model.Tag tag : entry.getTags()) {
            TagDto tagDto = new TagDto();
            tagDto.setId(tag.getId());
            tagDto.setTagName(tag.getTagName());
            dto.getTags().add(tagDto);
        }
        return dto;
    }
}
