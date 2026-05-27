package ua.ies.smartslot.controller;

import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import ua.ies.smartslot.dto.CurrentOccupancyDTO;
import ua.ies.smartslot.dto.DetailDashboardSummaryDTO;
import ua.ies.smartslot.dto.ParkSpotsTypeAvailablesDTO;
import ua.ies.smartslot.dto.SendMaxOccupancyDTO;
import ua.ies.smartslot.dto.SendMaxOccupancyRecordsDTO;
import ua.ies.smartslot.dto.SendOccupancyHistoryDTO;
import ua.ies.smartslot.dto.SendPeakTimesDTO;
import ua.ies.smartslot.enums.SpotType;
import ua.ies.smartslot.security.CustomUserDetails;
import ua.ies.smartslot.service.AnalyticsService;

@RestController
@Tag(name = "Analytics", description = "Endpoints analíticos de estatíticas e histórico de ocupação do parque de estacionamento")
public class AnalyticsController {
 
    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService){
        this.analyticsService= analyticsService;
    }

    @GetMapping("/parks/{parkId}/occupancy-history/live")
    @Operation(summary = "Obter histórico de ocupação em tempo real", description = "Retorna os dados de ocupação do parque para o dia atual em modo live.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Histórico de ocupação live obtido com sucesso", content = @Content(mediaType = "application/json", schema = @Schema(implementation = SendOccupancyHistoryDTO.class))),
        @ApiResponse(responseCode = "404", description = "Parque não encontrado", content = @Content),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content)
    })
    public ResponseEntity<SendOccupancyHistoryDTO> getLiveOccupancyHistory(
        @PathVariable Long parkId
    ) {
        return ResponseEntity.ok(
            analyticsService.getOccupancyHistory(
                parkId,
                null,
                LocalDate.now(ZoneId.of("Europe/Lisbon")),
                null,
                true
            )
        );
    }

    @GetMapping("/gestor/parks/occupancy-history")
    @Operation(
        summary = "Obter histórico de ocupação de um parque de estacionamento",
        description = "Devolve uma lista de objetos em que cada um corresponde ao número de lugares ocupados no parque de estacionamento num determinado instante. O intervalo temporal considerado pode corresponder a um dia, uma semana ou um mês."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Histórico de ocupação obtido com sucesso",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = SendOccupancyHistoryDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Pedido inválido"
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Sem autenticação"
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Utilizador sem premissão"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Parque não encontrado",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor",
            content = @Content
        )
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<SendOccupancyHistoryDTO> getOccupancyHistory(
        @AuthenticationPrincipal CustomUserDetails principal,
        @RequestParam(required = false) SpotType type,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ){
        return ResponseEntity.ok(analyticsService.getOccupancyHistory(principal.getParkId(), type, startDate, endDate, false));
    }

    @GetMapping("/parks/{parkId}/occupancy/current")
    @Operation(
        summary = "Obter ocupação atual de um parque de estacionamento",
        description = "Devolve o número de lugares ocupados no parque de estacionamento num determinado instante."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Ocupação atual obtida com sucesso",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = CurrentOccupancyDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Sem autenticação"
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Utilizador sem premissão"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Parque não encontrado",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor",
            content = @Content
        )
    })
    public ResponseEntity<CurrentOccupancyDTO> getCurrentOccupancy(@PathVariable Long parkId) {
        return ResponseEntity.ok(analyticsService.getCurrentOccupancy(parkId));
    }

    @GetMapping("/gestor/parks/history-dashboard/summary")
    @Operation(
        summary = "Obter Dashboard de histórico de um parque de estacionamento",
        description = "Devolve o número total de entradas no parque de estacionamento, a taxa média de ocupação do parque de estacionamento e o tempo médio de permanência no estacionamento em formato ISO 8601."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Resumo detalhado obtido com sucesso",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = DetailDashboardSummaryDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Sem autenticação"
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Utilizador sem premissão"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Parque não encontrado",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor",
            content = @Content
        )
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<DetailDashboardSummaryDTO> getDetailedDashboardSummary(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(analyticsService.getDetailedDashboardSummary(principal.getParkId()));
    }

    @GetMapping("/gestor/parks/peak-times")
    @Operation(
        summary = "Obter Horário de Pico para cada dia da semana de um parque de estacionamento",
        description = "Devolve, para cada dia da semana, a hora em que o parque de estacionamento regista a maior taxa de ocupação."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Horários de pico obtidos com sucesso",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = SendPeakTimesDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Sem autenticação"
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Utilizador sem premissão"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Parque não encontrado",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor",
            content = @Content
        )
    })  
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<SendPeakTimesDTO> getPeakTimes(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(analyticsService.getPeakTimes(principal.getParkId()));
    }

    @GetMapping("/gestor/parks/occupancy/max")
    @Operation(
        summary = "Obter número de ocorrências de ocupação total por tipo de lugar de um parque de estacionamento",
        description = "Devolve para cada tipo de lugar de um parque de estacionamento, o número de vezes que estes estiveram totalmente ocupados."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Dados de ocupação máxima obtidos com sucesso",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = SendMaxOccupancyDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Sem autenticação"
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Utilizador sem premissão"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Parque não encontrado",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor",
            content = @Content
        )
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<SendMaxOccupancyDTO> getMaxOccupancy(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(analyticsService.getMaxOccupancy(principal.getParkId()));
    }

    @GetMapping("/gestor/parks/occupancy/max/records")
    @Operation(
        summary = "Obter registos de ocupação total por tipo de lugar",
        description = "Devolve os registos em que os lugares de um determinado tipo (ou todos, caso não seja especificado) estiveram totalmente ocupados num parque de estacionamento."
    )
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Registos de ocupação total obtidos com sucesso",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = SendMaxOccupancyRecordsDTO.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Pedido inválido"
        ),
        @ApiResponse(
            responseCode = "401", 
            description = "Sem autenticação"
        ),
        @ApiResponse(
            responseCode = "403", 
            description = "Utilizador sem premissão"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Parque não encontrado",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Pedido inválido",
            content = @Content
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Erro interno do servidor",
            content = @Content
        )
    })
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<SendMaxOccupancyRecordsDTO> getMaxOccupancyRecords(@AuthenticationPrincipal CustomUserDetails principal, @RequestParam(required = false) SpotType type) {
        try{
            return ResponseEntity.ok(analyticsService.getMaxOccupancyRecords(principal.getParkId(), type));
        } catch(ResponseStatusException e){
            throw e;
        } catch(RuntimeException e){
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/gestor/parks/available/spots/type")
    @Operation(summary = "Obter tipos de lugares disponíveis", description = "Devolve os tipos de lugares que existem no parque")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Histórico de ocupação live obtido com sucesso", content = @Content(mediaType = "application/json", schema = @Schema(implementation = SendOccupancyHistoryDTO.class))),
        @ApiResponse(responseCode = "401", description = "Sem autenticação", content = @Content),
        @ApiResponse(responseCode = "403", description = "Utilizador sem premissão", content = @Content),
        @ApiResponse(responseCode = "404", description = "Parque não encontrado", content = @Content),
        @ApiResponse(responseCode = "500", description = "Erro interno do servidor", content = @Content)
    })

    public ResponseEntity<ParkSpotsTypeAvailablesDTO> getAvailableSpots(@AuthenticationPrincipal CustomUserDetails principal){
        return ResponseEntity.ok(analyticsService.getAvailableSpots(principal.getParkId()));
    }
}
