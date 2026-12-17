package tn.isims.location.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record ContratUpdateRequest(@Min(0) @Max(100) Integer niveauCarburantDepart,
                                   @Size(max = 1000) String observations) {
}
