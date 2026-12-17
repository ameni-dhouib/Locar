package tn.isims.location.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OptionChoixRequest(@NotNull Long optionId, @NotNull @Min(1) @Max(5) Integer quantite) {
}
