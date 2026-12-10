package ch.zli.m223.controller;

import java.util.List;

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

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import ch.zli.m223.dto.TagDto;
import ch.zli.m223.service.TagService;

@Path("/tags")
@Tag(name = "Tags", description = "Handling of tags")
public class TagController {

    @Inject
    TagService tagService;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Index all Tags.", description = "Returns a list of all tags.")
    public List<TagDto> index() {
        return tagService.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Get a Tag.", description = "Returns the tag with the given ID.")
    public TagDto show(@PathParam("id") Long id) {
        return toDto(tagService.findById(id));
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Create a Tag.", description = "Creates a new tag and returns it.")
    public TagDto create(@Valid TagDto dto) {
        return toDto(tagService.create(toEntity(dto)));
    }

    @PUT
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Update a Tag.", description = "Updates the tag with the given ID and returns it.")
    public TagDto update(@PathParam("id") Long id, @Valid TagDto dto) {
        return toDto(tagService.updateById(id, toEntity(dto)));
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Delete a Tag.", description = "Deletes the tag with the given ID. Entries keep existing but lose this tag.")
    public void delete(@PathParam("id") Long id) {
        tagService.deleteById(id);
    }

    private ch.zli.m223.model.Tag toEntity(TagDto dto) {
        ch.zli.m223.model.Tag tag = new ch.zli.m223.model.Tag();
        tag.setTagName(dto.getTagName());
        return tag;
    }

    private TagDto toDto(ch.zli.m223.model.Tag tag) {
        TagDto dto = new TagDto();
        dto.setId(tag.getId());
        dto.setTagName(tag.getTagName());
        return dto;
    }
}
