package com.recipe.controller;

import com.recipe.dto.RecipeDto;
import com.recipe.entity.Recipe;
import com.recipe.entity.User;
import com.recipe.exception.UnauthorizedAccessException;
import com.recipe.service.RecipeService;
import com.recipe.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/recipes")
public class RecipeController {

    private final RecipeService recipeService;
    private final UserService userService;

    public RecipeController(RecipeService recipeService, UserService userService) {
        this.recipeService = recipeService;
        this.userService = userService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "0") int page,
                       @RequestParam(required = false) String q,
                       Model model) {
        Page<Recipe> recipePage;
        if (q != null && !q.trim().isEmpty()) {
            recipePage = recipeService.search(q.trim(), page, 12);
            model.addAttribute("query", q.trim());
        } else {
            recipePage = recipeService.findAllPaginated(page, 12);
        }
        model.addAttribute("recipePage", recipePage);
        return "recipe/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model,
                         @AuthenticationPrincipal UserDetails userDetails) {
        Recipe recipe = recipeService.findById(id);
        model.addAttribute("recipe", recipe);
        if (userDetails != null) {
            User currentUser = userService.findByUsername(userDetails.getUsername());
            boolean isOwner = recipe.getAuthor().getId().equals(currentUser.getId());
            boolean isAdmin = "ROLE_ADMIN".equals(currentUser.getRole());
            model.addAttribute("isOwner", isOwner);
            model.addAttribute("canManage", isOwner || isAdmin);
        } else {
            model.addAttribute("isOwner", false);
            model.addAttribute("canManage", false);
        }
        return "recipe/detail";
    }

    @GetMapping("/my")
    public String myRecipes(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }
        User user = userService.findByUsername(userDetails.getUsername());
        model.addAttribute("recipes", recipeService.findByAuthor(user.getId()));
        return "recipe/my-recipes";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("recipe", new RecipeDto());
        return "recipe/create";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("recipe") RecipeDto dto,
                         BindingResult result,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "recipe/create";
        }
        User author = userService.findByUsername(userDetails.getUsername());
        Recipe recipe = recipeService.create(dto, author);
        redirectAttributes.addFlashAttribute("success", "Рецепт успешно опубликован!");
        return "redirect:/recipes/" + recipe.getId();
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model,
                               @AuthenticationPrincipal UserDetails userDetails) {
        Recipe recipe = recipeService.findById(id);
        User currentUser = userService.findByUsername(userDetails.getUsername());
        boolean isAdmin = "ROLE_ADMIN".equals(currentUser.getRole());
        if (!isAdmin && !recipe.getAuthor().getId().equals(currentUser.getId())) {
            throw new UnauthorizedAccessException("Вы можете редактировать только свои рецепты");
        }
        RecipeDto dto = new RecipeDto();
        dto.setId(recipe.getId());
        dto.setTitle(recipe.getTitle());
        dto.setDescription(recipe.getDescription());
        dto.setIngredients(recipe.getIngredients());
        dto.setInstructions(recipe.getInstructions());
        dto.setImageUrl(recipe.getImageUrl());
        dto.setFeatured(recipe.isFeatured());
        model.addAttribute("recipe", dto);
        return "recipe/edit";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("recipe") RecipeDto dto,
                         BindingResult result,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            dto.setId(id);
            return "recipe/edit";
        }
        User currentUser = userService.findByUsername(userDetails.getUsername());
        recipeService.update(id, dto, currentUser);
        redirectAttributes.addFlashAttribute("success", "Рецепт успешно обновлён!");
        return "redirect:/recipes/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id,
                         @AuthenticationPrincipal UserDetails userDetails,
                         RedirectAttributes redirectAttributes) {
        User currentUser = userService.findByUsername(userDetails.getUsername());
        recipeService.delete(id, currentUser);
        redirectAttributes.addFlashAttribute("success", "Рецепт удалён.");
        return "redirect:/recipes/my";
    }
}
