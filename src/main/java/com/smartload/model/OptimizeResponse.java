package com.smartload.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public class OptimizeResponse {

    @JsonProperty("truck_id")
    private String truckId;

    @JsonProperty("selected_order_ids")
    private List<String> selectedOrderIds;

    @JsonProperty("total_payout_cents")
    private long totalPayoutCents;

    @JsonProperty("total_weight_lbs")
    private long totalWeightLbs;

    @JsonProperty("total_volume_cuft")
    private long totalVolumeCuft;

    @JsonProperty("utilization_weight_percent")
    private double utilizationWeightPercent;

    @JsonProperty("utilization_volume_percent")
    private double utilizationVolumePercent;

    private OptimizeResponse() {}

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final OptimizeResponse response = new OptimizeResponse();

        public Builder truckId(String truckId) {
            response.truckId = truckId;
            return this;
        }

        public Builder selectedOrderIds(List<String> ids) {
            response.selectedOrderIds = ids;
            return this;
        }

        public Builder totalPayoutCents(long payout) {
            response.totalPayoutCents = payout;
            return this;
        }

        public Builder totalWeightLbs(long weight) {
            response.totalWeightLbs = weight;
            return this;
        }

        public Builder totalVolumeCuft(long volume) {
            response.totalVolumeCuft = volume;
            return this;
        }

        public Builder utilizationWeightPercent(double val) {
            response.utilizationWeightPercent = Math.round(val * 100.0) / 100.0;
            return this;
        }

        public Builder utilizationVolumePercent(double val) {
            response.utilizationVolumePercent = Math.round(val * 100.0) / 100.0;
            return this;
        }

        public OptimizeResponse build() {
            return response;
        }
    }

    public List<String> getSelectedOrderIds() { return selectedOrderIds; }
    public long getTotalPayoutCents() { return totalPayoutCents; }
    public double getUtilizationWeightPercent() { return utilizationWeightPercent; }
    public double getUtilizationVolumePercent() { return utilizationVolumePercent; }
}
