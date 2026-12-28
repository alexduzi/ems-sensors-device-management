package com.alexduzi.sensors.device.management.api.controller;

import com.alexduzi.sensors.device.management.api.client.SensorMonitoringClient;
import com.alexduzi.sensors.device.management.api.model.SensorDetailOutput;
import com.alexduzi.sensors.device.management.api.model.SensorInput;
import com.alexduzi.sensors.device.management.api.model.SensorMonitoringOutput;
import com.alexduzi.sensors.device.management.api.model.SensorOutput;
import com.alexduzi.sensors.device.management.common.IdGenerator;
import com.alexduzi.sensors.device.management.domain.model.Sensor;
import com.alexduzi.sensors.device.management.domain.model.SensorId;
import com.alexduzi.sensors.device.management.domain.repository.SensorRepository;
import io.hypersistence.tsid.TSID;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping(path = "/api/sensors")
@RequiredArgsConstructor
public class SensorController {
    private final SensorRepository sensorRepository;
    private final SensorMonitoringClient sensorMonitoringClient;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SensorOutput create(@Valid @RequestBody SensorInput input) {
        Sensor sensor = Sensor.builder()
                .id(new SensorId(IdGenerator.generateTSID()))
                .name(input.getName())
                .ip(input.getIp())
                .location(input.getLocation())
                .protocol(input.getProtocol())
                .model(input.getModel())
                .enabled(false)
                .build();
        sensor = sensorRepository.saveAndFlush(sensor);

        return convertToModel(sensor);
    }

    @PutMapping(path = "/{sensorId}")
    @ResponseStatus(HttpStatus.OK)
    public SensorOutput update(@PathVariable TSID sensorId,
                               @Valid @RequestBody SensorInput input) {
        Sensor sensor = getOrFail(sensorId);
        BeanUtils.copyProperties(input, sensor, "id", "enabled");
        sensor = sensorRepository.saveAndFlush(sensor);
        return this.convertToModel(sensor);
    }

    @DeleteMapping(path = "/{sensorId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable TSID sensorId) {
        Sensor sensor = getOrFail(sensorId);
        sensorRepository.deleteById(sensor.getId());
        sensorMonitoringClient.disableMonitoring(sensorId);
    }

    @GetMapping
    public Page<SensorOutput> search(@PageableDefault Pageable pageable) {
        Page<Sensor> sensors = sensorRepository.findAll(pageable);
        return sensors.map(this::convertToModel);
    }

    @GetMapping(path = "/{sensorId}")
    @ResponseStatus(HttpStatus.OK)
    public SensorOutput getSensor(@PathVariable TSID sensorId) {
        Sensor sensor = getOrFail(sensorId);
        return convertToModel(sensor);
    }

    @PutMapping(path = "/{sensorId}/enable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public SensorOutput enable(@PathVariable TSID sensorId) {
        Sensor sensor = getOrFail(sensorId);
        sensor.setEnabled(true);
        sensor = sensorRepository.saveAndFlush(sensor);
        sensorMonitoringClient.enableMonitoring(sensorId);
        return this.convertToModel(sensor);
    }

    @DeleteMapping(path = "/{sensorId}/enable")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void disable(@PathVariable TSID sensorId) {
        Sensor sensor = getOrFail(sensorId);
        sensor.setEnabled(false);
        sensorRepository.saveAndFlush(sensor);
        sensorMonitoringClient.disableMonitoring(sensorId);
    }

    @GetMapping(path = "/{sensorId}/detail")
    @ResponseStatus(HttpStatus.OK)
    public SensorDetailOutput getOneWithDetail(@PathVariable TSID sensorId) {
        Sensor sensor = getOrFail(sensorId);
        SensorMonitoringOutput monitoringOutput = sensorMonitoringClient.getDetail(sensorId);
        SensorOutput sensorOutput = convertToModel(sensor);
        return SensorDetailOutput.builder()
                .monitoring(monitoringOutput)
                .sensor(sensorOutput)
                .build();
    }

    private SensorOutput convertToModel(Sensor sensor) {
        return SensorOutput.builder()
                .id(sensor.getId().getValue())
                .name(sensor.getName())
                .ip(sensor.getIp())
                .location(sensor.getLocation())
                .protocol(sensor.getProtocol())
                .model(sensor.getModel())
                .enabled(sensor.getEnabled())
                .build();
    }

    private @NonNull Sensor getOrFail(TSID sensorId) {
        return sensorRepository.findById(new SensorId(sensorId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
