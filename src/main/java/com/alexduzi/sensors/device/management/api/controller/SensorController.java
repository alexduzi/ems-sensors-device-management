package com.alexduzi.sensors.device.management.api.controller;

import com.alexduzi.sensors.device.management.api.model.SensorInput;
import com.alexduzi.sensors.device.management.common.IdGenerator;
import com.alexduzi.sensors.device.management.domain.model.Sensor;
import com.alexduzi.sensors.device.management.domain.model.SensorId;
import com.alexduzi.sensors.device.management.domain.repository.SensorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path = "/api/sensors")
@RequiredArgsConstructor
public class SensorController {
    private final SensorRepository sensorRepository;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Sensor create(@RequestBody SensorInput input) {
        Sensor sensor = Sensor.builder()
                .id(new SensorId(IdGenerator.generateTSID()))
                .name(input.getName())
                .ip(input.getIp())
                .location(input.getLocation())
                .protocol(input.getProtocol())
                .model(input.getModel())
                .enabled(false)
                .build();
        return sensorRepository.saveAndFlush(sensor);
    }
}
