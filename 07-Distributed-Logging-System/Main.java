import java.time.Instant;
import java.util.Map;

public class Main {
    public enum LogLevel {
        DEBUG,
        INFO,
        WARN,
        ERROR,
        FATAL
    }

    public static class LogEntry {
        private String logID;
        private Instant timestamp;
        private String service;
        private String host;
        private LogLevel level;
        private String message;
        private String traceID;
        private String spanID;
        private Map<String, Object> fields;

        // Getters and Setters
        public String getLogID() { return logID; }
        public void setLogID(String logID) { this.logID = logID; }

        public Instant getTimestamp() { return timestamp; }
        public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

        public String getService() { return service; }
        public void setService(String service) { this.service = service; }

        public String getHost() { return host; }
        public void setHost(String host) { this.host = host; }

        public LogLevel getLevel() { return level; }
        public void setLevel(LogLevel level) { this.level = level; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }

        public String getTraceID() { return traceID; }
        public void setTraceID(String traceID) { this.traceID = traceID; }

        public String getSpanID() { return spanID; }
        public void setSpanID(String spanID) { this.spanID = spanID; }

        public Map<String, Object> getFields() { return fields; }
        public void setFields(Map<String, Object> fields) { this.fields = fields; }
    }

    public static void main(String[] args) {
        System.out.println("Distributed Logging System Design Pattern");
    }
}
