package com.magioli.recipesharing.recipe.dto;

import com.magioli.recipesharing.user.dto.RecipeSharingUserDto;

public record RecipeDto(
        Long id,
        String title,
        String description,
        String ingredients,
        String instructions,
        Integer servings,
        RecipeSharingUserDto userDto
) {
}
