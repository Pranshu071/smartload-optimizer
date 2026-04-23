package com.smartload;

import com.smartload.model.OptimizeRequest;
import com.smartload.model.OptimizeResponse;
import com.smartload.model.Order;
import com.smartload.model.Truck;
import com.smartload.service.LoadOptimizerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoadOptimizerServiceTest {

    private LoadOptimizerService service;

    @BeforeEach
    void setUp() {
        service = new LoadOptimizerService();
    }

    private Truck truck(long maxWeight, long maxVolume) {
        Truck t = new Truck();
        t.setId("truck-test");
        t.setMaxWeightLbs(maxWeight);
        t.setMaxVolumeCuft(maxVolume);
        return t;
    }

    private Order order(String id, long payout, long weight, long volume, String origin, String dest, boolean hazmat) {
        Order o = new Order();
        o.setId(id);
        o.setPayoutCents(payout);
        o.setWeightLbs(weight);
        o.setVolumeCuft(volume);
        o.setOrigin(origin);
        o.setDestination(dest);
        o.setPickupDate(LocalDate.of(2025, 12, 1));
        o.setDeliveryDate(LocalDate.of(2025, 12, 10));
        o.setHazmat(hazmat);
        return o;
    }

    private OptimizeRequest request(Truck truck, List<Order> orders) {
        OptimizeRequest req = new OptimizeRequest();
        req.setTruck(truck);
        req.setOrders(orders);
        return req;
    }

    @Test
    void sampleFromSpec_shouldPickOrd001AndOrd002() {
        Truck truck = truck(44000, 3000);
        truck.setId("truck-123");

        Order o1 = order("ord-001", 250000, 18000, 1200, "Los Angeles, CA", "Dallas, TX", false);
        Order o2 = order("ord-002", 180000, 12000, 900,  "Los Angeles, CA", "Dallas, TX", false);
        Order o3 = order("ord-003", 320000, 30000, 1800, "Los Angeles, CA", "Dallas, TX", true);
        o3.setPickupDate(LocalDate.of(2025, 12, 6));
        o3.setDeliveryDate(LocalDate.of(2025, 12, 8));

        OptimizeResponse resp = service.optimize(request(truck, Arrays.asList(o1, o2, o3)));

        assertEquals(430000, resp.getTotalPayoutCents());
        assertTrue(resp.getSelectedOrderIds().contains("ord-001"));
        assertTrue(resp.getSelectedOrderIds().contains("ord-002"));
        assertFalse(resp.getSelectedOrderIds().contains("ord-003"));
    }

    @Test
    void emptyOrders_shouldReturnZeroPayout() {
        Truck truck = truck(44000, 3000);
        OptimizeRequest req = new OptimizeRequest();
        req.setTruck(truck);
        req.setOrders(Collections.emptyList());

        OptimizeResponse resp = service.optimize(req);
        assertEquals(0, resp.getTotalPayoutCents());
        assertTrue(resp.getSelectedOrderIds().isEmpty());
    }

    @Test
    void allOrdersExceedWeight_shouldReturnEmpty() {
        Truck truck = truck(10000, 9999);
        Order o1 = order("o1", 100000, 15000, 100, "Chicago, IL", "Houston, TX", false);
        Order o2 = order("o2", 200000, 20000, 100, "Chicago, IL", "Houston, TX", false);

        OptimizeResponse resp = service.optimize(request(truck, Arrays.asList(o1, o2)));

        assertTrue(resp.getSelectedOrderIds().isEmpty());
        assertEquals(0, resp.getTotalPayoutCents());
    }

    @Test
    void hazmatAndNonHazmat_shouldNotMix() {
        Truck truck = truck(50000, 5000);
        Order nonHaz = order("non-haz", 100000, 5000, 500, "NYC", "LA", false);
        Order haz    = order("haz",     500000, 5000, 500, "NYC", "LA", true);

        OptimizeResponse resp = service.optimize(request(truck, Arrays.asList(nonHaz, haz)));

        assertEquals(500000, resp.getTotalPayoutCents());
        assertTrue(resp.getSelectedOrderIds().contains("haz"));
        assertFalse(resp.getSelectedOrderIds().contains("non-haz"));
    }

    @Test
    void differentLanes_shouldOnlyPickOneLane() {
        Truck truck = truck(50000, 5000);
        Order la2dallas = order("la-dal", 100000, 5000, 500, "Los Angeles, CA", "Dallas, TX", false);
        Order chi2nyc   = order("chi-nyc", 200000, 5000, 500, "Chicago, IL", "New York, NY", false);

        OptimizeResponse resp = service.optimize(request(truck, Arrays.asList(la2dallas, chi2nyc)));

        assertEquals(200000, resp.getTotalPayoutCents());
        assertTrue(resp.getSelectedOrderIds().contains("chi-nyc"));
        assertFalse(resp.getSelectedOrderIds().contains("la-dal"));
    }

    @Test
    void invalidDates_orderShouldBeExcluded() {
        Truck truck = truck(50000, 5000);
        Order badDates = order("bad", 999999, 1000, 100, "A", "B", false);
        badDates.setPickupDate(LocalDate.of(2025, 12, 10));
        badDates.setDeliveryDate(LocalDate.of(2025, 12, 5));

        Order good = order("good", 50000, 1000, 100, "A", "B", false);

        OptimizeResponse resp = service.optimize(request(truck, Arrays.asList(badDates, good)));

        assertFalse(resp.getSelectedOrderIds().contains("bad"));
        assertTrue(resp.getSelectedOrderIds().contains("good"));
    }

    @Test
    void utilizationCalculation_shouldBeCorrect() {
        Truck truck = truck(44000, 3000);
        Order o = order("o1", 100000, 22000, 1500, "A", "B", false);

        OptimizeResponse resp = service.optimize(request(truck, Collections.singletonList(o)));

        assertEquals(50.0, resp.getUtilizationWeightPercent(), 0.01);
        assertEquals(50.0, resp.getUtilizationVolumePercent(), 0.01);
    }

    @Test
    void performance_22Orders_shouldFinishQuickly() {
        Truck truck = truck(Long.MAX_VALUE / 22, Long.MAX_VALUE / 22);
        List<Order> orders = new java.util.ArrayList<>();
        for (int i = 0; i < 22; i++) {
            orders.add(order("ord-" + i, 10000 + i, 100, 100, "Origin", "Destination", false));
        }

        long start = System.currentTimeMillis();
        service.optimize(request(truck, orders));
        long elapsed = System.currentTimeMillis() - start;

        assertTrue(elapsed < 2000, "Optimization took too long: " + elapsed + "ms");
    }
}
