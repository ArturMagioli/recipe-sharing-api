package com.magioli.recipesharing.recipe;

import com.magioli.recipesharing.Client.entities.WeatherStatus;
import com.magioli.recipesharing.recipe.dto.RecipeDto;
import com.magioli.recipesharing.recipe.dto.RecipeRequestDto;
import com.magioli.recipesharing.recipe.service.RecipeService;
import com.magioli.recipesharing.user.dto.RecipeSharingUserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;

    @GetMapping
    public ResponseEntity<List<RecipeDto>> findRecipes(
            @RequestParam(name = "username", required = false) String username,
            @RequestParam(name = "title", required = false) String title) {
        List<RecipeDto> recipes = recipeService.getRecipes(username, title);
        return ResponseEntity.ok(recipes);
    }

    @PostMapping
    public ResponseEntity<RecipeDto> create(@RequestBody @Validated RecipeRequestDto newRecipe,
                                            Authentication authentication) {
        RecipeSharingUserDto userAuth = (RecipeSharingUserDto) authentication.getPrincipal();
        String userEmail = userAuth.email();
        RecipeDto createdRecipe = recipeService.create(newRecipe, userEmail);
        return ResponseEntity.ok(createdRecipe);
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> update(@RequestBody @Validated RecipeRequestDto recipeDto,
                                         @PathVariable(name = "id") Long recipeId,
                                         Authentication authentication) {
        RecipeSharingUserDto userAuth = (RecipeSharingUserDto) authentication.getPrincipal();
        String userEmail = userAuth.email();
        boolean isUpdated = recipeService.update(recipeId, recipeDto, userEmail);
        if (!isUpdated) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("It was not possible to update. Please try again later.");
        }

        return ResponseEntity.status(HttpStatus.NO_CONTENT).body("Recipe updated successfully!");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable(name = "id") Long recipeId, Authentication authentication) {
        RecipeSharingUserDto userAuth = (RecipeSharingUserDto) authentication.getPrincipal();
        String userEmail = userAuth.email();
        recipeService.delete(recipeId, userEmail);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PostMapping("/recommend")
    public ResponseEntity<RecipeDto> recommendRecipe(@RequestBody Map<String, String> ipRequest) {
        RecipeDto recommendedRecipe = recipeService.recommendRecipe(ipRequest.get("userIp"));
        return ResponseEntity.ok(recommendedRecipe);
    }
}
