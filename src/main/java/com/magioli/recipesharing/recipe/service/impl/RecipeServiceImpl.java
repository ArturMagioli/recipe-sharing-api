package com.magioli.recipesharing.recipe.service.impl;

import com.magioli.recipesharing.Client.WeatherClient;
import com.magioli.recipesharing.Client.entities.WeatherStatus;
import com.magioli.recipesharing.constants.ApplicationConstants;
import com.magioli.recipesharing.entities.Recipe;
import com.magioli.recipesharing.entities.RecipeSharingUser;
import com.magioli.recipesharing.exception.custom.ResourceNotFoundException;
import com.magioli.recipesharing.recipe.dto.RecipeDto;
import com.magioli.recipesharing.recipe.dto.RecipeRequestDto;
import com.magioli.recipesharing.recipe.service.RecipeService;
import com.magioli.recipesharing.repositories.RecipeRepository;
import com.magioli.recipesharing.repositories.RecipeSharingUserRepository;
import com.magioli.recipesharing.util.ClassConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RecipeServiceImpl implements RecipeService {

    private final RecipeRepository recipeRepository;
    private final RecipeSharingUserRepository userRepository;
    private final ClassConverter converter;
    private final WeatherClient weatherClient;
    private final Map<String, Double> standardTemperatureLimits = Map.ofEntries(Map.entry("t1", 28.0), Map.entry("t2", 2.0));

    @Override
    public List<RecipeDto> getRecipes(String username, String title) {
        List<Recipe> recipes;
        if (username != null && title != null) {
            recipes = recipeRepository.findRecipeByUsernameLikeAndTitleLike(username, title);
        } else if (username != null) {
            recipes = recipeRepository.findRecipeByUsernameLike(username);
        } else if (title != null) {
            recipes = recipeRepository.findRecipeByTitleContainingIgnoreCase(title);
        } else {
            recipes = recipeRepository.findAll();
        }

        return recipes.stream().map(this::convertToDto).toList();
    }

    @Transactional
    @Override
    public RecipeDto create(RecipeRequestDto newRecipe, String email) {
        if (!usesStandardMetricalSystem(newRecipe.ingredients())) {
            throw new BadCredentialsException("Invalid format for ingredients" +
                    " Use the valid format as follows: value unit type");
        }
        RecipeSharingUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        Recipe recipe = convertRecipeDtoToEntity(newRecipe);
        recipe.createIngredientList();
        user.addRecipe(recipe);
        Recipe createdRecipe = recipeRepository.save(recipe);
        return convertToDto(createdRecipe);
    }

    @Transactional
    @Override
    public boolean update(Long recipeId, RecipeRequestDto recipeDto, String email) {
        if (!usesStandardMetricalSystem(recipeDto.ingredients())) {
            throw new BadCredentialsException("Invalid format for ingredients" +
                    " Use the valid format as follows: value unit type");
        }
        RecipeSharingUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        Recipe targetRecipe = user.getRecipes().stream()
                .filter(recipe -> recipe.getId().equals(recipeId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Recipe not found with id: " + recipeId));
        targetRecipe.getIngredientList().clear();
        BeanUtils.copyProperties(recipeDto, targetRecipe);
        targetRecipe.createIngredientList();
        return true;
    }

    private boolean usesStandardMetricalSystem(String ingredients) {
        String[] ingredientArray = ingredients.split(",");
        List<String> standardUnits = ApplicationConstants.standardUnits;
        for(String ingredient : ingredientArray) {
            String unit = ingredient.split(" ")[1];
            if (!standardUnits.contains(unit)) {
                return false;
            }
        }
        return true;
    }

    @Transactional
    @Override
    public void delete(Long recipeId, String email) {
        RecipeSharingUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        Recipe recipe = recipeRepository.findById(recipeId)
                .orElseThrow(() -> new ResourceNotFoundException("recipe not found with id: " + recipeId));
        user.getRecipes().remove(recipe);
    }

    @Override
    public RecipeDto recommendRecipe(String ip) {
        Double temp = weatherClient.getCurrentWeatherConditions(ip)
                .currentConditions()
                .temp();
        Recipe recommendedRecipe = getRecipeAccordingTemperature(temp);
        return convertToDto(recommendedRecipe);
    }

    private Recipe getRecipeAccordingTemperature(Double temp) {
        if (temp > standardTemperatureLimits.get("t1")) {
            return recipeRepository.findWithoutInstructions("bake", "baking");
        }
        if (temp < standardTemperatureLimits.get("t2")) {
            return recipeRepository.findWithoutTypeIngredient("frozen");
        }
        return recipeRepository.findAnyRecipe();
    }

    private Recipe convertRecipeDtoToEntity(RecipeRequestDto recipeDto) {
        return new Recipe.RecipeBuilder()
                .title(recipeDto.title())
                .description(recipeDto.description())
                .ingredients(recipeDto.ingredients())
                .instructions(recipeDto.instructions())
                .servings(recipeDto.servings())
                .withoutUser()
                .build();
    }

    private RecipeDto convertToDto(Recipe recipe) {
        return new RecipeDto(recipe.getId(), recipe.getTitle(), recipe.getDescription(), recipe.getIngredients(),
                recipe.getInstructions(), recipe.getServings(), converter.convertUserToDto(recipe.getUser()));
    }
}
