package com.smartcampus.parking.service;

import com.smartcampus.parking.dto.*;
import com.smartcampus.parking.entity.*;
import com.smartcampus.parking.repository.ParkingSpotRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SpotService {

    private final ParkingSpotRepository spotRepository;

    public SpotService(ParkingSpotRepository spotRepository) {
        this.spotRepository = spotRepository;
    }

    /**
     * F2 / F4: list spots, every filter is optional.
     * Faculty spots are visible to Faculty and Admin only (canSeeFacultySpots).
     */
    public List<SpotResponse> findSpots(String zone, SpotStatus status, SpotType type, boolean canSeeFacultySpots) {
        if (type == SpotType.Faculty && !canSeeFacultySpots) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Faculty parking information is for faculty only");
        }
        return spotRepository.findAll().stream()
                .filter(s -> zone == null || s.getZoneName().equalsIgnoreCase(zone))
                .filter(s -> status == null || s.getStatus() == status)
                .filter(s -> type == null || s.getSpotType() == type)
                .filter(s -> canSeeFacultySpots || s.getSpotType() != SpotType.Faculty)
                .map(SpotResponse::from)
                .toList();
    }

    /** F3: the zones, taken from the zone_name column. */
    public List<ZoneSummary> findZones() {
        return groupByZone().entrySet().stream()
                .map(e -> new ZoneSummary(e.getKey(), e.getValue().size(),
                        e.getValue().stream().filter(s -> s.getStatus() == SpotStatus.Available).count()))
                .toList();
    }

    /** F7: congestion of one zone. */
    public CongestionResponse congestionOf(String zone) {
        List<ParkingSpot> spots = spotRepository.findAll().stream()
                .filter(s -> s.getZoneName().equalsIgnoreCase(zone))
                .toList();
        if (spots.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Zone not found: " + zone);
        }
        return buildCongestion(spots.get(0).getZoneName(), spots);
    }

    /** F5: admin dashboard = totals + congestion of every zone. */
    public DashboardResponse dashboard() {
        List<ParkingSpot> all = spotRepository.findAll();
        List<CongestionResponse> zones = groupByZone().entrySet().stream()
                .map(e -> buildCongestion(e.getKey(), e.getValue()))
                .toList();
        return new DashboardResponse(all.size(),
                count(all, SpotStatus.Available), count(all, SpotStatus.Occupied),
                count(all, SpotStatus.Maintenance), zones);
    }

    /** Admin creates a parking spot. Zones remain derived from Parking_Spots.zone_name. */
    public SpotResponse createSpot(com.smartcampus.parking.dto.CreateSpotRequest request) {
        if (spotRepository.existsBySpotNumber(request.spotNumber())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Spot number already exists");
        ParkingSpot spot = new ParkingSpot();
        spot.setSpotNumber(request.spotNumber());
        spot.setZoneName(request.zoneName());
        spot.setSpotType(request.spotType());
        spot.setStatus(SpotStatus.Available);
        return SpotResponse.from(spotRepository.save(spot));
    }

    /** F6: admin changes the status of one spot. */
    public SpotResponse updateStatus(Long id, SpotStatus status) {
        ParkingSpot spot = spotRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Spot not found: " + id));
        spot.setStatus(status);
        return SpotResponse.from(spotRepository.save(spot));
    }

    // ---- helpers ----
    private Map<String, List<ParkingSpot>> groupByZone() {
        return spotRepository.findAll().stream()
                .collect(Collectors.groupingBy(ParkingSpot::getZoneName, TreeMap::new, Collectors.toList()));
    }

    private long count(List<ParkingSpot> spots, SpotStatus status) {
        return spots.stream().filter(s -> s.getStatus() == status).count();
    }

    private CongestionResponse buildCongestion(String zone, List<ParkingSpot> spots) {
        long occupied = count(spots, SpotStatus.Occupied);
        int percent = CongestionCalculator.percent(occupied, spots.size());
        return new CongestionResponse(zone, spots.size(), occupied, percent, CongestionCalculator.level(percent));
    }
}
