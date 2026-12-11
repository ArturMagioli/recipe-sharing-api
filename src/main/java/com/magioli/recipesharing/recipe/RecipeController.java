package com.magioli.recipesharing.recipe;

import com.magioli.recipesharing.Client.entities.IPRequestDto;
import com.magioli.recipesharing.exception.dto.ExceptionResponseDto;
import com.magioli.recipesharing.recipe.dto.RecipeDto;
import com.magioli.recipesharing.recipe.dto.RecipeRequestDto;
import com.magioli.recipesharing.recipe.service.RecipeService;
import com.magioli.recipesharing.user.dto.RecipeSharingUserDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Recipes management", description = "Allow user to search, create, update, delete recipes. Also fetch a recommended recipe by API")
@RestController
@RequestMapping("/recipes")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class RecipeController {

    private final RecipeService recipeService;

    @Operation(summary = "Find recipes", description = "search stored recipes based on username owner and/or title")
    @ApiResponse(responseCode = "200",
        description = "Recipes retrieved successfully",
        content = @Content(mediaType = "application/json",
                array = @ArraySchema(schema = @Schema(implementation = RecipeDto.class))))
    @GetMapping
    public ResponseEntity<List<RecipeDto>> findRecipes(
            @RequestParam(name = "username", required = false) String username,
            @RequestParam(name = "title", required = false) String title) {
        List<RecipeDto> recipes = recipeService.getRecipes(username, title);
        return ResponseEntity.ok(recipes);
    }

    @Operation(summary = "Create recipe", description = "Allows users to create their own recipes")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                description = "Recipe created successfully",
                content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "400",
                description = "Invalid ingredients format",
                content = @Content(mediaType = "application/problem+json",
                        schema = @Schema(implementation = ExceptionResponseDto.class))),
            @ApiResponse(responseCode = "404",
                description = "User not found with the provided email",
                content = @Content(mediaType = "application/problem+json",
                        schema = @Schema(implementation = ExceptionResponseDto.class)))
    })
    @PostMapping
    public ResponseEntity<RecipeDto> create(@RequestBody @Validated RecipeRequestDto newRecipe,
                                            Authentication authentication) {
        RecipeSharingUserDto userAuth = (RecipeSharingUserDto) authentication.getPrincipal();
        String userEmail = userAuth.email();
        RecipeDto createdRecipe = recipeService.create(newRecipe, userEmail);
        return ResponseEntity.ok(createdRecipe);
    }

    @Operation(summary = "Update recipe", description = "Allows users to update their own recipes")
    @ApiResponses({
            @ApiResponse(responseCode = "204",
                description = "Recipe updated successfully"),
            @ApiResponse(responseCode = "400",
                    description = "Invalid ingredients format",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ExceptionResponseDto.class))),
            @ApiResponse(responseCode = "404",
                    description = "User or recipe not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ExceptionResponseDto.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<String> update(@RequestBody @Validated RecipeRequestDto recipeDto,
                                         @Parameter(name = "Recipe id", example = "54")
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

    @Operation(summary = "Delete recipe", description = "Allows user delete their own recipe by id")
    @ApiResponses({
            @ApiResponse(responseCode = "204",
                description = "Recipe deleted successfully"),
            @ApiResponse(responseCode = "404",
                    description = "User or recipe not found",
                    content = @Content(mediaType = "application/problem+json",
                            schema = @Schema(implementation = ExceptionResponseDto.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @Parameter(description = "recipe id", required = true)
            @PathVariable(name = "id")
            Long recipeId, Authentication authentication) {
        RecipeSharingUserDto userAuth = (RecipeSharingUserDto) authentication.getPrincipal();
        String userEmail = userAuth.email();
        recipeService.delete(recipeId, userEmail);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @Operation(summary = "Recommend recipe", description = "Recommends recipe based on weather conditions at the user's location")
    @ApiResponse(responseCode = "200",
            description = "Recipe was successfully recommended",
            content = @Content(mediaType = "application/json"))
    @PostMapping("/recommend")
    public ResponseEntity<RecipeDto> recommendRecipe(
            @Parameter(description = "User ip", example = "186.221.44.11")
            @RequestBody
            IPRequestDto ipRequest) {
        RecipeDto recommendedRecipe = recipeService.recommendRecipe(ipRequest.userIp());
        return ResponseEntity.ok(recommendedRecipe);
    }
}
