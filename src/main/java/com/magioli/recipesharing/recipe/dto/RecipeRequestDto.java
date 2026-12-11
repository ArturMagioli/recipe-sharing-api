package com.magioli.recipesharing.recipe.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Request data for create recipes")
public record RecipeRequestDto(

        @Schema(description = "Recipe title", example = "Spoon brigadeiro")
        @NotBlank(message = "Title must not be empty")
        String title,

        @Schema(description = "Recipe description", example = "Simple and easy recipe to eat with the family")
        String description,

        @Schema(description = "Comma-separated ingredients, structured with 3 inputs space-separated each: value unit type",
                example = "395 g condensed milk,4 g butter,25 tsp chocolaty")
        @NotBlank(message = "Ingredients must not be empty")
        String ingredients,

        @Schema(description = "Recipe instructions", example = "Put everything in the pan and stir for 10 minutes over medium heat")
        @NotBlank(message = "Instructions must not be empty")
        String instructions,

        @Schema(description = "Recipe number of servings", example = "5")
        @Min(value = 1, message = "The number of servings must be greater than zero")
        Integer servings
) {
}
