package com.springboot.banking_app.service.external;

import com.springboot.banking_app.repository.SystemConfigRepository;
import org.springframework.stereotype.Service;

@Service
public class ResilienceConfigService {

    public static final String SIMULATE_FAILURE_KEY = "payment_gateway.simulate_failure";

    private final SystemConfigRepository systemConfigRepository;

    public ResilienceConfigService(SystemConfigRepository systemConfigRepository) {
        this.systemConfigRepository = systemConfigRepository;
    }

    public boolean isSimulateFailureEnabled() {
        return systemConfigRepository.findById(SIMULATE_FAILURE_KEY)
                .map(config -> "true".equalsIgnoreCase(config.getConfigValue()))
                .orElse(false);
    }

    public void setSimulateFailure(boolean enabled) {
        var config = systemConfigRepository.findById(SIMULATE_FAILURE_KEY)
                .orElseGet(() -> {
                    var c = new com.springboot.banking_app.entity.SystemConfig();
                    c.setConfigKey(SIMULATE_FAILURE_KEY);
                    return c;
                });
        config.setConfigValue(String.valueOf(enabled));
        systemConfigRepository.save(config);
    }
}
