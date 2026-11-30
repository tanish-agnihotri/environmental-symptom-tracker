# environmental-symptom-tracker
A Java CLI tool that tracks daily medical symptoms and automatically correlates them with environmental factors using live weather APIs.

## The Problem
I experience unusual morning brain fog and localized headaches that neurology appointments haven't explained. Tracking these symptoms manually feels overly subjective and creates unhelpful variability. Because I live in a dorm on a bunk bed, I cannot rely on sleep-tracking apps. I need a tool that can automatically track objective environmental factors, like barometric pressure and humidity changes, and correlate them with my symptoms to help me and my neurologist find actionable patterns.

## How It Works
This is a Java command-line tool. When the user selects Option 1, **the program first explicitly prompts the user to enter their symptom status for the day (Yes/No) using an input validation loop.** Only after the user confirms their status does the program ping the Open-Meteo API to fetch the live barometric pressure, temperature, and humidity. It then combines the user's manual entry with the API response and saves it as a new row in a local CSV file located in a dedicated `data/` folder. The user can also run an "Analyze" command to calculate average pressure, temperature, and humidity on days with symptoms versus days without.

![System Diagram](System_Diagram.png)
*(Note: The editable source file `System_Diagram.drawio` is included in the root of this repository as per project requirements).*

## Tech Stack
- **Language:** Java 25+ (Tested on JDK 27, using compact source files and `IO`)
- **Libraries/External Tools:** 
  - `java.net.http.HttpClient` for sending GET requests to the API. 
  - `java.nio.file.Files` for clean file writing and directory creation.
  - Java's `IO` class (`IO.println` / `IO.readln`) for terminal input/output.
  - *Note: I purposely used manual String parsing (`lastIndexOf`, `indexOf`, and `substring`) for the JSON to avoid bloating the MVP with external libraries like Gson.*
- **Data Storage:** A local `symptoms_log.csv` file, automatically generated and stored in the `data/` directory.
- **Data Source:** The free Open-Meteo API for live barometric pressure, temperature, and humidity data.

## Folder Structure
- `src/Main.java` - The main application code.
- `data/symptoms_log.csv` - The local database where symptom and API data is stored (auto-generated upon first run).
- `System_Diagram.png` & `System_Diagram.drawio` - System architecture flowchart and editable source file.
- `Eisenhower_Matrix.pdf` - Project scoping document.

## Setup & Usage

**Prerequisites:** You must have **Java 25+** installed to run this project (commands below match JDK 27; if running JDK 25 or 26, match the `--release` version number or run without `--enable-preview`).

**1. Clone the repository:**
```bash
git clone https://github.com/tanish-agnihotri/environmental-symptom-tracker.git
cd environmental-symptom-tracker
```

**2. Compile the code:**
```bash
javac --enable-preview --release 27 src/Main.java
```

**3. Run the program:**
```bash
java --enable-preview -cp src Main
```

### Example Input & Output
```text
Welcome to the Environmental Symptom Tracker!

Main Menu:
1. Log Today's Data
2. Run Analysis
3. Exit
4. Clear/Delete Log
Choose an option: 1
Did you experience brain fog or a headache today? (Y/N): Y
Fetching current weather data for West Lafayette...
Success! Data saved to data/symptoms_log.csv.

Main Menu:
1. Log Today's Data
2. Run Analysis
3. Exit
4. Clear/Delete Log
Choose an option: 2

--- Analysis Results ---
[Days WITH Symptoms]
Avg Pressure: 985.8 hPa
Avg Temp: 9.6 C
Avg Humidity: 72.0 %

[Days WITHOUT Symptoms]
Avg Pressure: 1012.4 hPa
Avg Temp: 11.2 C
Avg Humidity: 60.0 %
------------------------
```

### Explicit Testing Milestone
To verify the program works end-to-end:
1. Run the program and select Option `1`.
2. When prompted, enter `Y` or `N` (try entering an invalid letter first to verify the input validation loop catches it).
3. Verify the program prints `"Success! Data saved to data/symptoms_log.csv."`
4. Select Option `2`. Verify the program outputs the calculated averages for Pressure, Temp, and Humidity without throwing any errors.
5. Select Option `4` to test the Schedule feature, which prompts for confirmation before deleting `data/symptoms_log.csv`.

## Roadmap
- [x] Add a feature to wipe previous entries if data was corrupted (Completed via `feature-clear-log` Git branch).
- [ ] Implement a terminal-based ASCII chart to visually plot pressure trends over the last 7 days.
- [ ] Allow the user to track multiple different symptoms (e.g., sleep quality, caffeine intake alongside headaches).

## Demo
[Video Walkthrough Link]([https://your-unlisted-youtube-link-here](https://drive.google.com/drive/folders/1Bg06yAQGxilWQ3L8OxT4wZnuho1D3qKN?usp=sharing))
