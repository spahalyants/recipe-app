package com.recipe.service;

import com.recipe.dto.RecipeDto;
import com.recipe.entity.Recipe;
import com.recipe.entity.User;
import com.recipe.exception.RecipeNotFoundException;
import com.recipe.exception.UnauthorizedAccessException;
import com.recipe.repository.RecipeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecipeServiceTest {

    @Mock
    private RecipeRepository recipeRepository;

    @InjectMocks
    private RecipeService recipeService;

    private User regularUser;
    private User adminUser;
    private User otherUser;
    private Recipe recipe;
    private RecipeDto recipeDto;

    @BeforeEach
    void setUp() {
        regularUser = new User();
        regularUser.setId(1L);
        regularUser.setUsername("user");
        regularUser.setRole("ROLE_USER");

        adminUser = new User();
        adminUser.setId(2L);
        adminUser.setUsername("admin");
        adminUser.setRole("ROLE_ADMIN");

        otherUser = new User();
        otherUser.setId(3L);
        otherUser.setUsername("other");
        otherUser.setRole("ROLE_USER");

        recipe = new Recipe();
        recipe.setId(1L);
        recipe.setTitle("Борщ");
        recipe.setDescription("Классический борщ");
        recipe.setIngredients("Свёкла, капуста");
        recipe.setInstructions("Варить 2 часа");
        recipe.setAuthor(regularUser);

        recipeDto = new RecipeDto();
        recipeDto.setTitle("Борщ");
        recipeDto.setDescription("Классический борщ");
        recipeDto.setIngredients("Свёкла, капуста");
        recipeDto.setInstructions("Варить 2 часа");
        recipeDto.setFeatured(true);
    }

    @Test
    void findById_existingId_returnsRecipe() {
        when(recipeRepository.findById(1L)).thenReturn(Optional.of(recipe));

        Recipe found = recipeService.findById(1L);

        assertEquals("Борщ", found.getTitle());
        verify(recipeRepository).findById(1L);
    }

    @Test
    void findById_missingId_throwsRecipeNotFoundException() {
        when(recipeRepository.findById(999L)).thenReturn(Optional.empty());

        RecipeNotFoundException ex = assertThrows(
                RecipeNotFoundException.class,
                () -> recipeService.findById(999L)
        );

        assertEquals(999L, ex.getRecipeId());
        assertTrue(ex.getMessage().contains("999"));
    }

    @Test
    void create_asRegularUser_ignoresFeaturedFlag() {
        when(recipeRepository.save(any(Recipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Recipe created = recipeService.create(recipeDto, regularUser);

        assertFalse(created.isFeatured());
        assertEquals(regularUser, created.getAuthor());
    }

    @Test
    void create_asAdmin_setsFeaturedFlag() {
        when(recipeRepository.save(any(Recipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Recipe created = recipeService.create(recipeDto, adminUser);

        assertTrue(created.isFeatured());
        assertEquals(adminUser, created.getAuthor());
    }

    @Test
    void update_asOwner_succeeds() {
        when(recipeRepository.findById(1L)).thenReturn(Optional.of(recipe));
        when(recipeRepository.save(any(Recipe.class))).thenAnswer(inv -> inv.getArgument(0));

        recipeDto.setTitle("Борщ обновлённый");
        Recipe updated = recipeService.update(1L, recipeDto, regularUser);

        assertEquals("Борщ обновлённый", updated.getTitle());
    }

    @Test
    void update_asOtherUser_throwsUnauthorized() {
        when(recipeRepository.findById(1L)).thenReturn(Optional.of(recipe));

        assertThrows(
                UnauthorizedAccessException.class,
                () -> recipeService.update(1L, recipeDto, otherUser)
        );

        verify(recipeRepository, never()).save(any());
    }

    @Test
    void update_asAdmin_succeeds() {
        when(recipeRepository.findById(1L)).thenReturn(Optional.of(recipe));
        when(recipeRepository.save(any(Recipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Recipe updated = recipeService.update(1L, recipeDto, adminUser);

        assertEquals("Борщ", updated.getTitle());
        assertTrue(updated.isFeatured());
    }

    @Test
    void delete_asOwner_succeeds() {
        when(recipeRepository.findById(1L)).thenReturn(Optional.of(recipe));

        recipeService.delete(1L, regularUser);

        verify(recipeRepository).delete(recipe);
    }

    @Test
    void delete_asOtherUser_throwsUnauthorized() {
        when(recipeRepository.findById(1L)).thenReturn(Optional.of(recipe));

        assertThrows(
                UnauthorizedAccessException.class,
                () -> recipeService.delete(1L, otherUser)
        );

        verify(recipeRepository, never()).delete(any());
    }

    @Test
    void delete_asAdmin_succeeds() {
        when(recipeRepository.findById(1L)).thenReturn(Optional.of(recipe));

        recipeService.delete(1L, adminUser);

        verify(recipeRepository).delete(recipe);
    }
}
