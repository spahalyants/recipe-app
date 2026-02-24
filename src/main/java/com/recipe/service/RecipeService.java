package com.recipe.service;

import com.recipe.dto.RecipeDto;
import com.recipe.entity.Recipe;
import com.recipe.entity.User;
import com.recipe.exception.RecipeNotFoundException;
import com.recipe.exception.UnauthorizedAccessException;
import com.recipe.repository.RecipeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RecipeService {

    private final RecipeRepository recipeRepository;

    public RecipeService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    public List<Recipe> findAll() {
        return recipeRepository.findAllByOrderByCreatedAtDesc();
    }

    public Page<Recipe> findAllPaginated(int page, int size) {
        return recipeRepository.findAll(
                PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }

    public Page<Recipe> search(String query, int page, int size) {
        return recipeRepository.search(query,
                PageRequest.of(page, size, Sort.by("createdAt").descending()));
    }

    public List<Recipe> findLatest() {
        return recipeRepository.findTop8ByOrderByCreatedAtDesc();
    }

    public List<Recipe> findFeatured() {
        return recipeRepository.findTop8ByFeaturedTrueOrderByCreatedAtDesc();
    }

    public List<Recipe> findByAuthor(Long authorId) {
        return recipeRepository.findByAuthorIdOrderByCreatedAtDesc(authorId);
    }

    public Recipe findById(Long id) {
        return recipeRepository.findById(id)
                .orElseThrow(() -> new RecipeNotFoundException(id));
    }

    private boolean isAdmin(User user) {
        return "ROLE_ADMIN".equals(user.getRole());
    }

    @Transactional
    public Recipe create(RecipeDto dto, User author) {
        Recipe recipe = new Recipe();
        recipe.setTitle(dto.getTitle());
        recipe.setDescription(dto.getDescription());
        recipe.setIngredients(dto.getIngredients());
        recipe.setInstructions(dto.getInstructions());
        recipe.setImageUrl(dto.getImageUrl());
        recipe.setAuthor(author);
        if (isAdmin(author)) {
            recipe.setFeatured(dto.isFeatured());
        }
        return recipeRepository.save(recipe);
    }

    @Transactional
    public Recipe update(Long id, RecipeDto dto, User currentUser) {
        Recipe recipe = findById(id);
        if (!isAdmin(currentUser) && !recipe.getAuthor().getId().equals(currentUser.getId())) {
            throw new UnauthorizedAccessException("Вы можете редактировать только свои рецепты");
        }
        recipe.setTitle(dto.getTitle());
        recipe.setDescription(dto.getDescription());
        recipe.setIngredients(dto.getIngredients());
        recipe.setInstructions(dto.getInstructions());
        recipe.setImageUrl(dto.getImageUrl());
        if (isAdmin(currentUser)) {
            recipe.setFeatured(dto.isFeatured());
        }
        return recipeRepository.save(recipe);
    }

    @Transactional
    public void delete(Long id, User currentUser) {
        Recipe recipe = findById(id);
        if (!isAdmin(currentUser) && !recipe.getAuthor().getId().equals(currentUser.getId())) {
            throw new UnauthorizedAccessException("Вы можете удалять только свои рецепты");
        }
        recipeRepository.delete(recipe);
    }
}
