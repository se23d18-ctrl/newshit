package mn.runclaim.service;

import mn.runclaim.dto.ApiDtos.CoordinateRequest;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class GeoService {
    private static final double EARTH_RADIUS_METERS = 6_371_000.0;

    public double distanceMeters(List<CoordinateRequest> points) {
        double total = 0.0;
        for (int i = 1; i < points.size(); i++) {
            total += haversine(points.get(i - 1), points.get(i));
        }
        return total;
    }

    public List<CoordinateRequest> closePolygonIfPossible(List<CoordinateRequest> points) {
        if (points.size() < 4) {
            return List.of();
        }
        List<CoordinateRequest> polygon = new ArrayList<>(points);
        CoordinateRequest first = polygon.get(0);
        CoordinateRequest last = polygon.get(polygon.size() - 1);
        if (haversine(first, last) > 75) {
            polygon.add(first);
        }
        return polygon;
    }

    public double polygonAreaSquareMeters(List<CoordinateRequest> polygon) {
        if (polygon.size() < 4) {
            return 0.0;
        }
        double avgLat = polygon.stream().mapToDouble(CoordinateRequest::latitude).average().orElse(0.0);
        double cosLat = Math.cos(Math.toRadians(avgLat));
        double area = 0.0;
        for (int i = 0; i < polygon.size() - 1; i++) {
            double x1 = Math.toRadians(polygon.get(i).longitude()) * EARTH_RADIUS_METERS * cosLat;
            double y1 = Math.toRadians(polygon.get(i).latitude()) * EARTH_RADIUS_METERS;
            double x2 = Math.toRadians(polygon.get(i + 1).longitude()) * EARTH_RADIUS_METERS * cosLat;
            double y2 = Math.toRadians(polygon.get(i + 1).latitude()) * EARTH_RADIUS_METERS;
            area += x1 * y2 - x2 * y1;
        }
        return Math.abs(area / 2.0);
    }

    private double haversine(CoordinateRequest a, CoordinateRequest b) {
        double dLat = Math.toRadians(b.latitude() - a.latitude());
        double dLng = Math.toRadians(b.longitude() - a.longitude());
        double lat1 = Math.toRadians(a.latitude());
        double lat2 = Math.toRadians(b.latitude());
        double h = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return 2 * EARTH_RADIUS_METERS * Math.atan2(Math.sqrt(h), Math.sqrt(1 - h));
    }
}
