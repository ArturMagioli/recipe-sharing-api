package com.magioli.recipesharing.recipe.dto;

import com.magioli.recipesharing.user.dto.RecipeSharingUserDto;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "A stored Recipe")
public record RecipeDto(

        @Schema(description = "Recipe id", example = "54")
        Long id,

        @Schema(description = "Recipe title", example = "Spoon brigadeiro")
        String title,

        @Schema(description = "Recipe description", example = "Simple and easy recipe to eat with the family")
        String description,

        @Schema(description = "Comma-separated ingredients, structured with 3 inputs space-separated each: value unit type",
                example = "395 g condensed milk,4 g butter,25 tsp chocolaty")
        String ingredients,

        @Schema(description = "Recipe instructions", example = "Put everything in the pan and stir for 10 minutes over medium heat")
        String instructions,

        @Schema(description = "Recipe number of servings", example = "5")
        Integer servings,

        @Schema(description = "Creator of the recipe")
        RecipeSharingUserDto userDto
) {
}
