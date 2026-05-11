# Ride Booking Resilience Demo

Academic Spring Boot demo for Circuit Breaker and Bulkhead patterns with Resilience4j in a microservices setup.

## Modules

- `mock-driver-service` on port `8081`
- `booking-service` on port `8082`

## Stack

- Java 17+
- Spring Boot 3.3
- Spring Cloud OpenFeign
- Resilience4j 2.2
- Spring Boot Actuator
- Lombok

## Run locally

Use a Java 17+ JDK. On this machine, Java 26 is available, so you can run:

```bash
export JAVA_HOME=/usr/lib/jvm/java-26-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
cd ./projects/ride-booking-resilience-demo
mvn clean test
```

Start the services in separate terminals:

```bash
cd ./projects/ride-booking-resilience-demo
export JAVA_HOME=/usr/lib/jvm/java-26-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
mvn -pl mock-driver-service spring-boot:run
```

```bash
cd ./projects/ride-booking-resilience-demo
export JAVA_HOME=/usr/lib/jvm/java-26-openjdk
export PATH="$JAVA_HOME/bin:$PATH"
mvn -pl booking-service spring-boot:run
```

## Main endpoints

### Booking service

- `POST /api/rides/book`
- `GET /api/rides/resilience/circuit-breaker`
- `GET /api/rides/resilience/bulkhead`

Example booking request:

```bash
curl -X POST http://localhost:8082/api/rides/book \
  -H "Content-Type: application/json" \
  -d '{"riderName":"Ada","pickupLocation":"Campus","dropoffLocation":"Library"}'
```

### Mock driver service

- `POST /mock/driver/match`
- `POST /mock/driver/control/failure?enabled=true|false`
- `POST /mock/driver/control/slow?enabled=true|false`
- `DELETE /mock/driver/control/reset`

## Resilience scenarios

### Circuit breaker

1. Force failures with `POST /mock/driver/control/failure?enabled=true`
2. Send 10 booking requests
3. Inspect `GET /api/rides/resilience/circuit-breaker`
4. Send one more request and observe `DRIVER_SERVICE_UNAVAILABLE`
5. Disable forced failure and wait 15 seconds
6. Send 3 probe requests and confirm the circuit closes again

### Bulkhead

1. Enable slow mode with `POST /mock/driver/control/slow?enabled=true`
2. Fire 8 concurrent booking requests
3. Expect 5 requests to enter and 3 to return `CAPACITY_EXCEEDED`

## Automated demo script

Run the scripted checks after both services are up:

```bash
cd ./projects/ride-booking-resilience-demo
chmod +x test_resilience.sh
./test_resilience.sh
```

## IntelliJ setup

1. Open `./projects/ride-booking-resilience-demo`
2. Set Project SDK to Java 17 or newer
3. Set the Maven importer and runner JDK to the same SDK
4. Enable annotation processing
5. Install the Lombok IntelliJ plugin if it is not already installed
