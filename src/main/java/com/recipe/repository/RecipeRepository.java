package com.recipe.repository;

import com.recipe.entity.Recipe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    @EntityGraph(attributePaths = {"author"})
    List<Recipe> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"author"})
    List<Recipe> findTop8ByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"author"})
    List<Recipe> findByAuthorIdOrderByCreatedAtDesc(Long authorId);

    @EntityGraph(attributePaths = {"author"})
    List<Recipe> findTop8ByFeaturedTrueOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"author"})
    Page<Recipe> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"author"})
    Optional<Recipe> findById(Long id);

    @EntityGraph(attributePaths = {"author"})
    @Query("SELECT r FROM Recipe r WHERE LOWER(r.title) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(r.description) LIKE LOWER(CONCAT('%', :q, '%'))")
    Page<Recipe> search(@Param("q") String query, Pageable pageable);
}
