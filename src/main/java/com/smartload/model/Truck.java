package com.smartload.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public class Truck {

    @NotBlank(message = "Truck id is required")
    private String id;

    @Positive(message = "Max weight must be greater than zero")
    @JsonProperty("max_weight_lbs")
    private long maxWeightLbs;

    @Positive(message = "Max volume must be greater than zero")
    @JsonProperty("max_volume_cuft")
    private long maxVolumeCuft;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public long getMaxWeightLbs() { return maxWeightLbs; }
    public void setMaxWeightLbs(long maxWeightLbs) { this.maxWeightLbs = maxWeightLbs; }

    public long getMaxVolumeCuft() { return maxVolumeCuft; }
    public void setMaxVolumeCuft(long maxVolumeCuft) { this.maxVolumeCuft = maxVolumeCuft; }
}
