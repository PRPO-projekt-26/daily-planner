package si.skupina7.api;

import java.time.LocalDate;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import si.skupina7.api.model.DailyOverview;
import si.skupina7.cdi.PlannerService;
import si.skupina7.cdi.UserService;

/**
 * Internal REST endpoints for service-to-service communication (e.g., daily-planner-notifier).
 * Protected by InternalServiceKeyFilter via the X-Service-Key header.
 */
@ApplicationScoped
@Path("/internal")
@Produces(MediaType.APPLICATION_JSON)
public class InternalResource {

    private final UserService userService;
    private final PlannerService plannerService;

    @Inject
    public InternalResource(UserService userService, PlannerService plannerService) {
        this.userService = userService;
        this.plannerService = plannerService;
    }

    // Lightweight DTO matching UserInfo in daily-planner-notifier
    public record InternalUserDto(String id, String email) {}

    @GET
    @Path("/users")
    public List<InternalUserDto> getUsers() {
        return userService.getAllUsers().stream()
                .map(u -> new InternalUserDto(u.id(), u.email()))
                .toList();
    }

    @GET
    @Path("/users/{userId}/daily")
    public Response getDailySummary(
            @PathParam("userId") String userId,
            @QueryParam("date") String dateStr) {

        LocalDate date = (dateStr != null && !dateStr.isBlank())
                ? LocalDate.parse(dateStr)
                : LocalDate.now();

        var overview = plannerService.getDailyOverview(userId, date);
        if (overview == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        DailyOverview dto = PlannerResource.to_Dto_DailyOverview(overview);
        return Response.ok(dto).build();
    }
}
