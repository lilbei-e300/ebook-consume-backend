package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import tch.com.identityservice.entity.SystemLog;
import tch.com.identityservice.repository.SystemLogRepository;
import tch.com.identityservice.service.interfaces.SystemLogService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = lombok.AccessLevel.PRIVATE)
public class SystemLogServiceImpl implements SystemLogService {

    Logger logger = LoggerFactory.getLogger(SystemLogServiceImpl.class);
    SystemLogRepository systemLogRepository;

    @Override
    public void logAdminAction(String actionType, String description) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication != null ? authentication.getName() : "System";

        SystemLog systemLog = SystemLog.builder()
                .logLevel("INFO")
                .source("ADMIN")
                .action(actionType)
                .message(description)
                .username(username)
                .timestamp(LocalDateTime.now())
                .build();

        try {
            systemLogRepository.save(systemLog);
            logger.info("Admin Action: [{}] {} - {}", username, actionType, description);
        } catch (Exception e) {
            logger.error("Failed to save admin action log: {}", e.getMessage());
        }
    }

    @Override
    public void logSystem(String logLevel, String source, String message) {
        SystemLog systemLog = SystemLog.builder()
                .logLevel(logLevel)
                .source(source)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();

        try {
            systemLogRepository.save(systemLog);

            switch (logLevel.toUpperCase()) {
                case "ERROR":
                    logger.error("[{}] {}", source, message);
                    break;
                case "WARN":
                    logger.warn("[{}] {}", source, message);
                    break;
                case "INFO":
                default:
                    logger.info("[{}] {}", source, message);
                    break;
            }
        } catch (Exception e) {
            logger.error("Failed to save system log: {}", e.getMessage());
        }
    }

    @Override
    public void logInfo(String source, String message, String username) {
        SystemLog systemLog = SystemLog.builder()
                .logLevel("INFO")
                .source(source)
                .message(message)
                .username(username)
                .timestamp(LocalDateTime.now())
                .build();

        try {
            systemLogRepository.save(systemLog);
            logger.info("[{}] {} {}", source, message, username != null ? "- User: " + username : "");
        } catch (Exception e) {
            logger.error("Failed to save info log: {}", e.getMessage());
        }
    }

    @Override
    public List<SystemLog> getLogs(String startTime, String endTime, String logLevel, String source) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime start = startTime != null ? LocalDateTime.parse(startTime, formatter)
                : LocalDateTime.now().minusDays(7);
        LocalDateTime end = endTime != null ? LocalDateTime.parse(endTime, formatter) : LocalDateTime.now();

        if (logLevel != null && source != null) {
            return systemLogRepository.findByTimestampBetweenAndLogLevelAndSource(start, end, logLevel, source);
        } else if (logLevel != null) {
            return systemLogRepository.findByTimestampBetweenAndLogLevel(start, end, logLevel);
        } else if (source != null) {
            return systemLogRepository.findByTimestampBetweenAndSource(start, end, source);
        } else {
            return systemLogRepository.findByTimestampBetween(start, end);
        }
    }
}