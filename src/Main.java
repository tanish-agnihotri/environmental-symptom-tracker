import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.List;



void main() {
    boolean running = true;

    IO.println("Welcome to the Environmental Symptom Tracker!");

    // Main menu loop
    while (running) {
        IO.println("\nMain Menu:");
        IO.println("1. Log Today's Data");
        IO.println("2. Run Analysis");
        IO.println("3. Exit");
        IO.println("4. Clear/Delete Log");

        String input = IO.readln("Choose an option: ");
        int choice = 0;

        try {
            choice = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            IO.println("Invalid input. Please enter a number.");
            // Restart loop immediately so the else block below doesn't print a second error message
            continue;
        }

        if (choice == 1) {
            logData();
        } else if (choice == 2) {
            analyzeData();
        } else if (choice == 3) {
            running = false;
            IO.println("Goodbye!");
        } else if (choice == 4) {
            clearLog();
        } else {
            IO.println("Invalid choice. Please enter 1, 2, 3, or 4.");
        }
    }
}

void logData() {
    String symptom = "";

    while (!symptom.equals("Y") && !symptom.equals("N")) {
        symptom = IO.readln("Did you experience brain fog or a headache today? (Y/N): ").toUpperCase();
        if (!symptom.equals("Y") && !symptom.equals("N")) {
            IO.println("Invalid input. Please enter 'Y' for Yes or 'N' for No.");
        }
    }

    IO.println("Fetching current weather data for West Lafayette...");

    try {

        // I chose Java's built-in HttpClient so I wouldn't have to install external 
        // libraries just to make a simple GET request.
        HttpClient client = HttpClient.newHttpClient();

        // Hardcoded to West Lafayette, IN coordinates since this tool is scoped for local campus tracking
        String url = "https://api.open-meteo.com/v1/forecast?latitude=40.4259&longitude=-86.9081&current=temperature_2m,relative_humidity_2m,surface_pressure";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        String json = response.body();

        // Parse manually instead of adding a Gson/Jackson dependency to keep the MVP lightweight and self-contained
        String tempStr = extractJsonValue(json, "\"temperature_2m\":");
        String humidityStr = extractJsonValue(json, "\"relative_humidity_2m\":");
        String pressureStr = extractJsonValue(json, "\"surface_pressure\":");

        String date = LocalDate.now().toString();
        String csvLine = date + "," + symptom + "," + pressureStr + "," + tempStr + "," + humidityStr + "\n";

        Path dataDir = Path.of("data");
        if (!Files.exists(dataDir)) {
            Files.createDirectory(dataDir);
        }

        Path filePath = Path.of("data/symptoms_log.csv");

        // Include a header row on first creation so the exported CSV is easy to read in Excel or share with a neurologist
        if (!Files.exists(filePath)) {
            Files.writeString(filePath, "Date,Symptom,Pressure,Temp,Humidity\n");
        }

        // StandardOpenOption.APPEND is required because Files.writeString overwrites the file by default
        Files.writeString(filePath, csvLine, StandardOpenOption.APPEND);
        IO.println("Success! Data saved to data/symptoms_log.csv.");

    } catch (Exception e) {
        IO.println("Error saving data. Make sure you have internet and file permissions.");
    }
}

void analyzeData() {
    Path filePath = Path.of("data/symptoms_log.csv");
    if (!Files.exists(filePath)) {
        IO.println("No data found! Please log some data first.");
        return;
    }

    try {
        List<String> lines = Files.readAllLines(filePath);
        if (lines.size() <= 1) {
            IO.println("Not enough data to analyze yet. Please log more days.");
            return;
        }

        double headachePressure = 0, headacheTemp = 0, headacheHumidity = 0;
        int headacheDays = 0;
        double clearPressure = 0, clearTemp = 0, clearHumidity = 0;
        int clearDays = 0;

        // Start at index 1 to skip the header row
        for (int i = 1; i < lines.size(); i++) {
            String[] parts = lines.get(i).split(",");
            if (parts.length < 5) {
                // Skip malformed or blank rows rather than crashing the entire analysis
                continue;
            }

            String symptom = parts[1];
            double pressure = Double.parseDouble(parts[2]);
            double temp = Double.parseDouble(parts[3]);
            double humidity = Double.parseDouble(parts[4]);

            if (symptom.equals("Y")) {
                headachePressure += pressure;
                headacheTemp += temp;
                headacheHumidity += humidity;
                headacheDays++;
            } else if (symptom.equals("N")) {
                clearPressure += pressure;
                clearTemp += temp;
                clearHumidity += humidity;
                clearDays++;
            }
        }

        IO.println("\n--- Analysis Results ---");
        if (headacheDays > 0) {
            IO.println("[Days WITH Symptoms]");
            IO.println("Avg Pressure: " + String.format("%.2f", headachePressure / headacheDays) + " hPa");
            IO.println("Avg Temperature: " + String.format("%.2f", headacheTemp / headacheDays) + " °C");
            IO.println("Avg Humidity: " + String.format("%.2f", headacheHumidity / headacheDays) + "%");
        } else {
            IO.println("No headache days logged yet.");
        }

        if (clearDays > 0) {
            IO.println("[Days WITHOUT Symptoms]");
            IO.println("Avg Pressure: " + String.format("%.2f", clearPressure / clearDays) + " hPa");
            IO.println("Avg Temperature: " + String.format("%.2f", clearTemp / clearDays) + " °C");
            IO.println("Avg Humidity: " + String.format("%.2f", clearHumidity / clearDays) + "%");
        } else {
            IO.println("No clear days logged yet.");
        }
        IO.println("------------------------");

    } catch (Exception e) {
        IO.println("Error reading the data file.");
    }
}

void clearLog() {
    String confirm = IO.readln("Are you sure you want to delete all logged data? This cannot be undone. (Y/N): ").toUpperCase();

    if (confirm.equals("Y")) {
        try {
            Files.deleteIfExists(Path.of("data/symptoms_log.csv"));
            IO.println("Log file successfully deleted. Starting fresh!");
        } catch (Exception e) {
            IO.println("Failed to delete log file.");
        }
    } else {
        IO.println("Deletion cancelled. Your data is safe.");
    }
}

String extractJsonValue(String json, String key) {
    // Use lastIndexOf instead of indexOf because Open-Meteo sends a "current_units" block
    // before the actual "current" values, so indexOf would accidentally grab "hPa"/"°C" instead of numbers
    int keyIndex = json.lastIndexOf(key);
    if (keyIndex == -1) {
        return "0";
    }

    int startIndex = keyIndex + key.length();
    int endIndex = json.indexOf(",", startIndex);
    // The final field in the JSON object ends with '}' rather than a comma
    if (endIndex == -1) {
        endIndex = json.indexOf("}", startIndex);
    }

    return json.substring(startIndex, endIndex).trim();

}