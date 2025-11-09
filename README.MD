# My Weather SDK

This SDK allows you to easily fetch weather data from OpenWeather and cache it in your application.
It supports **on-demand** and **polling** modes, handles caching for up to 10 cities, and provides a simple interface for integration into Spring Boot projects.

---

## Build and Publish to Local Maven Repository

To build the SDK and publish it to your local Maven repository, run the following command in the SDK project:

```bash
./gradlew clean publishToMavenLocal
```

---

## Add SDK to Your Project

Add the SDK dependency to your `build.gradle`:

```groovy
implementation("com.alexandr44.weatherclient:my-weather-sdk:1.0.0")
```

Then refresh dependencies and build your project:

```bash
./gradlew clean build --refresh-dependencies
```

---

## Configuration

Add the OpenWeather API URL to your `application.yml`:

```yaml
weather:
  sdk:
    url: https://api.openweathermap.org/data/2.5
```

> Replace the URL if the OpenWeather API endpoint changes.

---

## Using the SDK

The SDK provides a `WeatherClientFactory` as a **Spring Singleton Bean**. You can inject it anywhere in your code:

```java
@Autowired //or better via constructor injection
private WeatherClientFactory weatherClientFactory;
```

### Create a Weather Client

You can create a `WeatherClient` by passing your OpenWeather API key:

```java
final WeatherClient weatherClient = weatherClientFactory.create(
    new WeatherSdkProperties("your-api-key")
);
```

Or provide more detailed configuration:

```java
final WeatherClient weatherClient = weatherClientFactory.create(
    new WeatherSdkProperties("your-api-key")
        .setUnits("metric")           // Metric system for temperature
        .setLang("en")                // Language of the response
        .setMode(WeatherSdkMode.ON_DEMAND) // Mode: ON_DEMAND or POLLING
        .setPollingTimeoutSec(600)   // Polling timeout in seconds (for POLLING mode)
);
```

**Configuration Options:**

* `units` — Metric system for temperature (`metric`, `imperial`, etc.)
* `lang` — Response language (e.g., `en`, `ru`)
* `mode` — `ON_DEMAND` (fetch on request) or `POLLING` (pre-fetch periodically)
* `pollingTimeoutSec` — Interval in seconds for updating cached data in polling mode

---

## Request Weather

Fetch weather information using the `requestWeather` method:

```java
try {
    final WeatherResponse weatherResponse = weatherClient.requestWeather("Ufa");
} catch (WeatherException e) {
    log.error("Failed to fetch weather: {}", e.getMessage());
    throw new RuntimeException(e);
}
```

The SDK throws a checked `WeatherException`, so you **must handle it**.

---

### Deleting a WeatherClient

If you no longer need a `WeatherClient` instance, you can delete it via the factory:

```java
weatherClientFactory.delete(apiKey);
```

After deletion, any calls to the deleted WeatherClient instance will throw a WeatherException:
```java
try {
    weatherClient.requestWeather("Ufa"); // This will fail if client was deleted
} catch (WeatherException e) {
    log.error(e.getMessage());
}
```
This ensures that removed clients cannot be used accidentally after being deleted.

---

## Notes

* The SDK caches weather data for up to **10 cities** at a time. Older entries are evicted automatically.
* Cached data is considered **fresh for 10 minutes** by default. After that, it is updated on demand or by the polling scheduler.
* `WeatherClientFactory` ensures that **two clients with the same key cannot be created**.
* Use **polling mode** if you want zero-latency responses for repeated requests.
* `WeatherSdkProperties` allows flexible configuration per client.

---

## Example Spring Boot Integration

```java
@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherService {

    private final WeatherClientFactory weatherClientFactory;

    private WeatherClient weatherClient;

    @PostConstruct
    void init() {
        weatherClient = weatherClientFactory.create(
            new WeatherSdkProperties("your-api-key")
                .setUnits("metric")
                .setLang("en")
                .setMode(WeatherSdkMode.ON_DEMAND)
                .setPollingTimeoutSec(600)
        );
    }

    public WeatherResponse requestWeather(final String city) {
        try {
            return weatherClient.requestWeather(city);
        } catch (WeatherException e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }

}
```

This example demonstrates creating a client and fetching weather data in a Spring Boot application.

---
