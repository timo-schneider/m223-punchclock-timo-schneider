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

import ch.zli.m223.dto.CategoryDto;
import ch.zli.m223.model.Category;
import ch.zli.m223.service.CategoryService;

@Path("/categories")
@Tag(name = "Categories", description = "Handling of categories")
public class CategoryController {

    @Inject
    CategoryService categoryService;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Index all Categories.", description = "Returns a list of all categories.")
    public List<CategoryDto> index() {
        return categoryService.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Get a Category.", description = "Returns the category with the given ID.")
    public CategoryDto show(@PathParam("id") Long id) {
        return toDto(categoryService.findById(id));
    }

    @POST
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Create a Category.", description = "Creates a new category and returns it.")
    public CategoryDto create(@Valid CategoryDto dto) {
        return toDto(categoryService.create(toEntity(dto)));
    }

    @PUT
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Update a Category.", description = "Updates the category with the given ID and returns it.")
    public CategoryDto update(@PathParam("id") Long id, @Valid CategoryDto dto) {
        return toDto(categoryService.updateById(id, toEntity(dto)));
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Delete a Category.", description = "Deletes the category with the given ID. Its entries are kept but lose the category.")
    public void delete(@PathParam("id") Long id) {
        categoryService.deleteById(id);
    }

    private Category toEntity(CategoryDto dto) {
        Category category = new Category();
        category.setCategoryName(dto.getCategoryName());
        return category;
    }

    private CategoryDto toDto(Category category) {
        CategoryDto dto = new CategoryDto();
        dto.setId(category.getId());
        dto.setCategoryName(category.getCategoryName());
        return dto;
    }
}
