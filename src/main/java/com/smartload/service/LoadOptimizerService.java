package com.smartload.service;
import com.smartload.model.OptimizeRequest;
import com.smartload.model.OptimizeResponse;
import com.smartload.model.Order;
import com.smartload.model.Truck;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
public class LoadOptimizerService {
    private static final Logger log = LoggerFactory.getLogger(LoadOptimizerService.class);
    private static final int MAX_ORDERS = 22;
    public OptimizeResponse optimize(OptimizeRequest request) {
        Truck truck = request.getTruck();
        List<Order> allOrders = request.getOrders();
        List<Order> validOrders = allOrders.stream()
                .filter(this::isDateValid)
                .toList();
        if (validOrders.isEmpty()) {
            log.warn("No orders passed date validation for truck {}", truck.getId());
            return buildEmptyResponse(truck);
        }
        Map<String, List<Order>> byLane = validOrders.stream()
                .collect(Collectors.groupingBy(Order::getLane));
        OptimizeResponse best = buildEmptyResponse(truck);
        for (Map.Entry<String, List<Order>> entry : byLane.entrySet()) {
            List<Order> laneOrders = entry.getValue();
            List<Order> nonHazmat = laneOrders.stream().filter(o -> !o.isHazmat()).collect(Collectors.toList());
            List<Order> hazmat    = laneOrders.stream().filter(Order::isHazmat).collect(Collectors.toList());
            OptimizeResponse nonHazmatResult = runBitmaskDP(truck, nonHazmat);
            OptimizeResponse hazmatResult    = runBitmaskDP(truck, hazmat);
            OptimizeResponse laneWinner = nonHazmatResult.getTotalPayoutCents() >= hazmatResult.getTotalPayoutCents()
                    ? nonHazmatResult : hazmatResult;
            if (laneWinner.getTotalPayoutCents() > best.getTotalPayoutCents()) {
                best = laneWinner;
            }
        }
        return best;
    }
    private OptimizeResponse runBitmaskDP(Truck truck, List<Order> orders) {
        if (orders.isEmpty()) {
            return buildEmptyResponse(truck);
        }
        int n = Math.min(orders.size(), MAX_ORDERS);
        int totalSubsets = 1 << n;
        long bestPayout = 0;
        int  bestMask   = 0;
        for (int mask = 1; mask < totalSubsets; mask++) {
            long totalWeight = 0;
            long totalVolume = 0;
            long totalPayout = 0;
            for (int bit = 0; bit < n; bit++) {
                if ((mask & (1 << bit)) != 0) {
                    Order o = orders.get(bit);
                    totalWeight += o.getWeightLbs();
                    totalVolume += o.getVolumeCuft();
                    totalPayout += o.getPayoutCents();
                    if (totalWeight > truck.getMaxWeightLbs() || totalVolume > truck.getMaxVolumeCuft()) {
                        break;
                    }
                }
            }
            if (totalWeight <= truck.getMaxWeightLbs()
                    && totalVolume <= truck.getMaxVolumeCuft()
                    && totalPayout > bestPayout) {
                bestPayout = totalPayout;
                bestMask   = mask;
            }
        }
        return buildResponse(truck, orders, bestMask, n);
    }
    private boolean isDateValid(Order order) {
        if (order.getPickupDate() == null || order.getDeliveryDate() == null) {
            return false;
        }
        return !order.getDeliveryDate().isBefore(order.getPickupDate());
    }
    private OptimizeResponse buildResponse(Truck truck, List<Order> orders, int bestMask, int n) {
        List<String> selectedIds = new ArrayList<>();
        long weight = 0, volume = 0, payout = 0;
        for (int bit = 0; bit < n; bit++) {
            if ((bestMask & (1 << bit)) != 0) {
                Order o = orders.get(bit);
                selectedIds.add(o.getId());
                weight  += o.getWeightLbs();
                volume  += o.getVolumeCuft();
                payout  += o.getPayoutCents();
            }
        }
        double weightUtil = truck.getMaxWeightLbs() > 0
                ? (weight * 100.0) / truck.getMaxWeightLbs() : 0.0;
        double volumeUtil = truck.getMaxVolumeCuft() > 0
                ? (volume * 100.0) / truck.getMaxVolumeCuft() : 0.0;
        return OptimizeResponse.builder()
                .truckId(truck.getId())
                .selectedOrderIds(selectedIds)
                .totalPayoutCents(payout)
                .totalWeightLbs(weight)
                .totalVolumeCuft(volume)
                .utilizationWeightPercent(weightUtil)
                .utilizationVolumePercent(volumeUtil)
                .build();
    }
    private OptimizeResponse buildEmptyResponse(Truck truck) {
        return OptimizeResponse.builder()
                .truckId(truck.getId())
                .selectedOrderIds(Collections.emptyList())
                .totalPayoutCents(0)
                .totalWeightLbs(0)
                .totalVolumeCuft(0)
                .utilizationWeightPercent(0.0)
                .utilizationVolumePercent(0.0)
                .build();
    }
}
