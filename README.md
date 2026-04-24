# 5COSC022W Coursework: Smart Campus JAX-RS REST API

## 1. Project Overview

This project is a RESTful Smart Campus API built with JAX-RS (Jersey), Maven, and Apache Tomcat.

It manages three main resource types:

- `Room`
- `Sensor`
- `SensorReading`

The API is designed around the coursework brief and uses in-memory Java collections only.

## 2. Technologies Used

- Java
- Maven
- JAX-RS (Jersey)
- Apache Tomcat 9
- JSON
- In-memory storage using `HashMap` and `ArrayList`

## 3. API Design Summary

### Main Resources

- A `Room` represents a physical location on campus.
- A `Sensor` belongs to exactly one room.
- A `SensorReading` belongs to exactly one sensor.

### Resource Relationships

- A room stores a list of linked sensor IDs.
- A sensor stores its current value and room ID.
- A sensor also has a history of readings.
- Posting a reading updates the parent sensor's `currentValue`.

## 4. Project Structure

```text
src/main/java/com/westminster/smartcampus/
  config/
    AppConfig.java
  model/
    Room.java
    Sensor.java
    SensorReading.java
    ErrorMessage.java
  store/
    CampusStore.java
  resource/
    DiscoveryResource.java
    RoomResource.java
    SensorResource.java
    SensorReadingResource.java
  exception/
    RoomNotEmptyException.java
    LinkedResourceNotFoundException.java
    SensorUnavailableException.java
  mapper/
    RoomNotEmptyExceptionMapper.java
    LinkedResourceNotFoundExceptionMapper.java
    SensorUnavailableExceptionMapper.java
    GlobalExceptionMapper.java
  filter/
    ApiLoggingFilter.java
```

## 5. Running the Project

### 5.1 Prerequisites

- Java JDK
- Apache NetBeans
- Apache Tomcat 9

### 5.2 Open, Build, and Run

1. Open the project in Apache NetBeans.
2. Run **Clean and Build**.
3. After a successful build, run the project.

This project is deployed and executed on Apache Tomcat 9.

### 5.3 API Base URL

After deployment, access the API at:

```text
http://localhost:8080/smart-campus-api/api/v1
```

## 6. Endpoint Summary

- `GET http://localhost:8080/smart-campus-api/api/v1`
- `GET http://localhost:8080/smart-campus-api/api/v1/rooms`
- `POST http://localhost:8080/smart-campus-api/api/v1/rooms`
- `GET http://localhost:8080/smart-campus-api/api/v1/rooms/{roomId}`
- `DELETE http://localhost:8080/smart-campus-api/api/v1/rooms/{roomId}`
- `GET http://localhost:8080/smart-campus-api/api/v1/sensors`
- `POST http://localhost:8080/smart-campus-api/api/v1/sensors`
- `GET http://localhost:8080/smart-campus-api/api/v1/sensors/{sensorId}/readings`
- `POST http://localhost:8080/smart-campus-api/api/v1/sensors/{sensorId}/readings`

## 7. Business Rules

- A room cannot be deleted if sensors are still assigned to it.
- A sensor can only be created if the given `roomId` exists.
- A sensor in `MAINTENANCE` state cannot accept new readings.
- Posting a reading updates the parent sensor's `currentValue`.

## 8. Error Handling Summary

- `409 Conflict` -> room still has linked sensors
- `422 Unprocessable Entity` -> invalid linked room in sensor creation
- `403 Forbidden` -> sensor is in maintenance and cannot accept readings
- `500 Internal Server Error` -> unexpected runtime error without exposing a raw stack trace

### Example Error Response

```json
{
  "errorMessage": "Room LIB-301 still has assigned sensors.",
  "errorCode": 409
}
```

## 9. Testing

The API can be tested with Postman or curl using the following base URL:

```text
http://localhost:8080/smart-campus-api/api/v1
```

### Example Discovery Response

```json
{
  "version": "v1",
  "contact": "campus-ops@westminster.ac.uk",
  "resources": {
    "rooms": "/api/v1/rooms",
    "sensors": "/api/v1/sensors"
  }
}
```

## 10. Sample curl Commands

`-H` specifies a request header.  
`-d` supplies the request body data.

### 10.1 Discovery Endpoint

**Method:** `GET`  
**URL:** `http://localhost:8080/smart-campus-api/api/v1`

```bash
curl -X GET "http://localhost:8080/smart-campus-api/api/v1"
```

### 10.2 Create a Room

**Method:** `POST`  
**URL:** `http://localhost:8080/smart-campus-api/api/v1/rooms`  
**Header (`-H`):** `Content-Type: application/json`  
**Body:**

```json
{
  "id": "LIB-301",
  "name": "Library Quiet Study",
  "capacity": 40
}
```

**Body Data (`-d`):** the JSON request body sent to the API.

```bash
curl -X POST "http://localhost:8080/smart-campus-api/api/v1/rooms" -H "Content-Type: application/json" -d "{\"id\":\"LIB-301\",\"name\":\"Library Quiet Study\",\"capacity\":40}"
```

### 10.3 Get a Room by ID

**Method:** `GET`  
**URL:** `http://localhost:8080/smart-campus-api/api/v1/rooms/LIB-301`

```bash
curl -X GET "http://localhost:8080/smart-campus-api/api/v1/rooms/LIB-301"
```

### 10.4 Create a Sensor

**Method:** `POST`  
**URL:** `http://localhost:8080/smart-campus-api/api/v1/sensors`  
**Header (`-H`):** `Content-Type: application/json`  
**Body:**

```json
{
  "id": "CO2-001",
  "type": "CO2",
  "status": "ACTIVE",
  "currentValue": 425.5,
  "roomId": "LIB-301"
}
```

**Body Data (`-d`):** the JSON request body sent to the API.

```bash
curl -X POST "http://localhost:8080/smart-campus-api/api/v1/sensors" -H "Content-Type: application/json" -d "{\"id\":\"CO2-001\",\"type\":\"CO2\",\"status\":\"ACTIVE\",\"currentValue\":425.5,\"roomId\":\"LIB-301\"}"
```

### 10.5 Filter Sensors by Type

**Method:** `GET`  
**URL:** `http://localhost:8080/smart-campus-api/api/v1/sensors?type=CO2`

```bash
curl -X GET "http://localhost:8080/smart-campus-api/api/v1/sensors?type=CO2"
```

### 10.6 Post a Sensor Reading

**Method:** `POST`  
**URL:** `http://localhost:8080/smart-campus-api/api/v1/sensors/CO2-001/readings`  
**Header (`-H`):** `Content-Type: application/json`  
**Body:**

```json
{
  "value": 438.2
}
```

**Body Data (`-d`):** the JSON request body sent to the API.

```bash
curl -X POST "http://localhost:8080/smart-campus-api/api/v1/sensors/CO2-001/readings" -H "Content-Type: application/json" -d "{\"value\":438.2}"
```

### 10.7 Invalid Sensor Creation for a Missing Room

**Method:** `POST`  
**URL:** `http://localhost:8080/smart-campus-api/api/v1/sensors`  
**Header (`-H`):** `Content-Type: application/json`  
**Body:**

```json
{
  "id": "CO2-999",
  "type": "CO2",
  "status": "ACTIVE",
  "currentValue": 500,
  "roomId": "NO-ROOM"
}
```

**Body Data (`-d`):** the JSON request body sent to the API.

```bash
curl -X POST "http://localhost:8080/smart-campus-api/api/v1/sensors" -H "Content-Type: application/json" -d "{\"id\":\"CO2-999\",\"type\":\"CO2\",\"status\":\"ACTIVE\",\"currentValue\":500,\"roomId\":\"NO-ROOM\"}"
```

### 10.8 Delete a Room That Still Has Sensors

**Method:** `DELETE`  
**URL:** `http://localhost:8080/smart-campus-api/api/v1/rooms/LIB-301`

```bash
curl -X DELETE "http://localhost:8080/smart-campus-api/api/v1/rooms/LIB-301"
```

## 11. Conceptual Report / Written Answers

### Part 1: Service Architecture & Setup

#### 1. Project & Application Configuration

**Question:** In your report, explain the default lifecycle of a JAX-RS Resource class. Is a new instance instantiated for every incoming request, or does the runtime treat it as a singleton? Elaborate on how this architectural decision impacts the way you manage and synchronize your in-memory data structures (maps/lists) to prevent data loss or race conditions.

**Answer:**  
By default, JAX-RS resource classes are per-request, so a new instance is usually created for each request. In my project, shared data is not stored inside resource instances. It is stored in `CampusStore` using static `HashMap` collections.

This means the data persists across requests, but it is shared mutable state. Because plain `HashMap` and `ArrayList` are not thread-safe, concurrent requests could cause race conditions in a real system. For this coursework I kept the store simple, but a production system would need synchronization or thread-safe collections.

#### 2. The "Discovery" Endpoint

**Question:** Why is the provision of "Hypermedia" (links and navigation within responses) considered a hallmark of advanced RESTful design (HATEOAS)? How does this approach benefit client developers compared to static documentation?

**Answer:**  
HATEOAS means the API helps clients discover where to go next by returning links in responses. In my project, the discovery endpoint returns links to `/api/v1/rooms` and `/api/v1/sensors`.

This helps client developers because they do not have to rely only on static documentation. The API becomes more self-describing and easier to navigate.

### Part 2: Room Management

#### 1. Room Resource Implementation

**Question:** When returning a list of rooms, what are the implications of returning only IDs versus returning the full room objects? Consider network bandwidth and client-side processing.

**Answer:**  
Returning only IDs uses less bandwidth, but the client then needs extra requests to fetch the full room details. Returning full room objects uses more bandwidth, but it reduces client-side work and gives all useful data in one response.

In my implementation, `GET /api/v1/rooms` returns full room objects. I chose this because it is simpler for the client and more practical for this coursework API.

#### 2. Room Deletion & Safety Logic

**Question:** Is the DELETE operation idempotent in your implementation? Provide a detailed justification by describing what happens if a client mistakenly sends the exact same DELETE request for a room multiple times.

**Answer:**  
Yes, the DELETE operation is idempotent because repeating the same request does not keep changing the server state. If a room is deleted once, later DELETE requests return `404`, but the room is already gone.

If the room still has sensors assigned, my API returns `409 Conflict` and does not delete it. Repeating the same DELETE again still leaves the room unchanged, so the operation is idempotent in terms of final state.

### Part 3: Sensor Operations & Linking

#### 1. Sensor Resource & Integrity

**Question:** We explicitly use the `@Consumes(MediaType.APPLICATION_JSON)` annotation on the POST method. Explain the technical consequences if a client attempts to send data in a different format, such as `text/plain` or `application/xml`. How does JAX-RS handle this mismatch?

**Answer:**  
`@Consumes(MediaType.APPLICATION_JSON)` tells JAX-RS that the method only accepts JSON. If a client sends `text/plain` or `application/xml`, the request does not match the method's expected media type.

JAX-RS normally rejects that request before the business logic runs, usually with `415 Unsupported Media Type`. In my project, this protects the POST methods because they are designed to deserialize JSON into `Room`, `Sensor`, and `SensorReading` objects.

#### 2. Filtered Retrieval & Search

**Question:** You implemented this filtering using `@QueryParam`. Contrast this with an alternative design where the type is part of the URL path (e.g., `/api/v1/sensors/type/CO2`). Why is the query parameter approach generally considered superior for filtering and searching collections?

**Answer:**  
I used `GET /api/v1/sensors?type=CO2` because query parameters are better for filtering a collection. The client is still requesting the same sensors collection, but with an optional condition applied.

A path like `/api/v1/sensors/type/CO2` makes the filter look like a different resource. Query parameters are more flexible for filtering and searching, especially if more filters are added later.

### Part 4: Deep Nesting with Sub-Resources

#### 1. The Sub-Resource Locator Pattern

**Question:** Discuss the architectural benefits of the Sub-Resource Locator pattern. How does delegating logic to separate classes help manage complexity in large APIs compared to defining every nested path (e.g., `sensors/{id}/readings/{rid}`) in one massive controller class?

**Answer:**  
The Sub-Resource Locator pattern keeps nested resource logic in a separate class. In my project, `SensorResource` handles `/sensors`, while `SensorReadingResource` handles `/sensors/{sensorId}/readings`.

This makes the code easier to read and maintain. It avoids putting all nested paths into one large controller class and keeps related logic grouped together.

### Part 5: Advanced Error Handling, Exception Mapping & Logging

#### 2. Dependency Validation (422 Unprocessable Entity)

**Question:** Why is HTTP 422 often considered more semantically accurate than a standard 404 when the issue is a missing reference inside a valid JSON payload?

**Answer:**  
`422 Unprocessable Entity` is more accurate here because the endpoint itself is valid and the JSON format is valid, but one value inside the payload is semantically wrong. In my project, that happens when a sensor is posted with a `roomId` that does not exist.

A `404` usually means the URL itself does not point to a valid resource. Here, the problem is inside the request body, so `422` gives a more precise meaning.

#### 4. The Global Safety Net (500)

**Question:** From a cybersecurity standpoint, explain the risks associated with exposing internal Java stack traces to external API consumers. What specific information could an attacker gather from such a trace?

**Answer:**  
Exposing stack traces is dangerous because they reveal internal details about the application. An attacker could learn class names, package names, file paths, method names, frameworks, and sometimes library details.

That information can help an attacker understand the system structure and look for weaknesses. In my project, the global `ExceptionMapper<Throwable>` prevents this by returning a generic `500` response instead of a raw stack trace.

#### 5. API Request & Response Logging Filters

**Question:** Why is it advantageous to use JAX-RS filters for cross-cutting concerns like logging, rather than manually inserting `Logger.info()` statements inside every single resource method?

**Answer:**  
JAX-RS filters are better for logging because logging is a cross-cutting concern that applies to the whole API. If logging is written inside every resource method, the code becomes repetitive and harder to maintain.

In my project, the logging filter handles request and response logging in one place using `ContainerRequestFilter` and `ContainerResponseFilter`. This keeps the resource classes cleaner and makes the logging behavior consistent across all endpoints.
