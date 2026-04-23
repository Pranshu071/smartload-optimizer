package com.smartload.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class OptimizeRequest {

    @Valid
    @NotNull(message = "Truck details are required")
    private Truck truck;

    @Valid
    @NotEmpty(message = "Orders list cannot be empty")
    @Size(max = 22, message = "Too many orders — max 22 supported")
    private List<Order> orders;

    public Truck getTruck() { return truck; }
    public void setTruck(Truck truck) { this.truck = truck; }

    public List<Order> getOrders() { return orders; }
    public void setOrders(List<Order> orders) { this.orders = orders; }
}
