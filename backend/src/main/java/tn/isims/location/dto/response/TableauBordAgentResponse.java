package tn.isims.location.dto.response;

import java.time.LocalDate;
import java.util.List;

public record TableauBordAgentResponse(LocalDate date, Long agenceId, List<ReservationResponse> departs,
                                       List<ReservationResponse> retours) {
}
