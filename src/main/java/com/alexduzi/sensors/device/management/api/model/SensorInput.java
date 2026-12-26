package com.alexduzi.sensors.device.management.api.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SensorInput {
    @NotBlank(message = "Name is required")
    private String name;
    @NotBlank(message = "Ip is required")
    private String ip;
    @NotBlank(message = "Location is required")
    private String location;
    @NotBlank(message = "Protocol is required")
    private String protocol;
    @NotBlank(message = "Model is required")
    private String model;
}
