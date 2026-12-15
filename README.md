# Spring Boot Deep Dive

A practical exploration of Spring Boot and the Java backend ecosystem, focusing on advanced concepts, framework internals, data access strategies, performance optimization, and production-ready engineering.

This repository serves as a hands-on technical reference for understanding Spring Boot's underlying mechanisms and implementing scalable backend patterns.

---

## Areas of Exploration

### 01. Spring Data JPA & Hibernate
- Entity relationships and mapping strategies
- Fetching strategies (`LAZY` vs. `EAGER`)
- Persistence context and entity lifecycle
- Transaction management
- `N+1` query problem and optimization
- Entity graphs and fetch joins
- Optimistic and pessimistic locking

### 02. Data Retrieval & Query Optimization
- Pagination and sorting
- Dynamic filtering and query composition
- Spring Data JPA Specifications
- Criteria API
- JPQL and native queries
- DTO and interface projections

### 03. Spring Boot Internals
- IoC container and dependency injection
- Bean lifecycle and scopes
- Auto-configuration mechanics
- Spring MVC request lifecycle
- Filters and interceptors
- AOP and dynamic proxy mechanisms
- Application events and asynchronous execution

### 04. REST API Engineering
- RESTful API design principles
- Request and response DTO patterns
- Input validation and global exception handling
- API versioning strategies
- Idempotency guarantees
- API documentation with OpenAPI / Swagger

### 05. Database Engineering
- SQL query execution plans and optimization
- Indexing strategies
- Transactions and isolation levels
- Database locking and deadlock prevention
- Connection pooling (HikariCP)
- Schema migrations (Flyway / Liquibase)

### 06. Security
- Spring Security filter chain architecture
- Authentication and authorization flows
- JWT and refresh token rotation strategies
- OAuth2 and OpenID Connect (OIDC)
- Role-based (RBAC) and permission-based access control

### 07. Testing & Production Readiness
- Unit and integration testing with JUnit 5 and Mockito
- Sliced and full-context testing (`@SpringBootTest`)
- Integration testing with Testcontainers
- Containerization with Docker and Docker Compose
- Observability: structured logging, metrics, and Spring Boot Actuator

### 08. Advanced Backend Concepts
- Distributed caching with Redis
- Event-driven architecture with Apache Kafka
- Asynchronous processing and thread pool tuning
- Microservices fundamentals
- Distributed systems patterns (resilience, rate limiting, distributed locks)

---

## Technology Stack

- **Language & Framework:** Java, Spring Boot
- **Data Access:** Spring Data JPA, Hibernate, PostgreSQL, MySQL
- **Security:** Spring Security, OAuth2 / JWT
- **Build & Testing:** Maven, JUnit 5, Mockito, Testcontainers
- **Infrastructure & Messaging:** Docker, Redis, Apache Kafka

---

## Repository Structure

```text
spring-boot-deep-dive/
├── phase-01-jpa-hibernate/
├── phase-02-data-retrieval/
│   ├── pagination/
│   ├── sorting/
│   ├── dynamic-filtering/
│   ├── specifications/
│   └── dto-projections/
├── phase-03-spring-boot-internals/
├── phase-04-rest-api-engineering/
├── phase-05-database-engineering/
├── phase-06-security/
├── phase-07-testing-production/
└── phase-08-advanced-backend/
```
---
## 02. Data Retrieval & Query Optimization
### Pagination 
```What is pagination?```
>Pagination means dividing a large collection of record into small groups called pages
- Most relational databases support pagination through SQL .
>select * 
> from user 
> limit 5 offset 0

#### Spring DataJpa provide 3 provide 3 important concept

- Pageable
- PageRequest
- Page<T\>
```
A. Pageable is an interface that describe pagination information
like pageNumber, pageSize , sorting Information.
pageNumebr start with O .

B. PageRequest is concrete implementation of Pageable .It returns Pageable 
implmeatation . 
PageRequest.of(pageNumber , pageSize) ;
Pagerequest.of(pageNumber, pageSize , Sorting.of("price").ascending()) 

C.Page 
Page<T> represents a Page of retreived data along with page related metadata.
Example: 

Pageable pageable = PageRequest.of(pageNumber, pageSizee)
Page<Product> products = produRepo.findALl(pageable) ;

Now we can get
products.getSize() , 
products.getcontent(),
prodoct.hasNext(),
product.hasPrevious()
and more useful methods
```
### Page vs Slice vs List
Its about return type it can be 

- Page<T\>
- Slice<T\>
- List<T\>

```
Page<Products> prudcts;
it provide total page , total element , total size page related info
to get total Element it runs coslt sql 
 select count(*) 
from produts 
 ```
``` 
Slice<Product> products
slice retriev data by hasnextSlice()
Slice only find size +1 extra record .so that it know is next slice need to retrieve

```
```
List
it only return row data .no meta data about paginaton or slice or dividing part

```

## Architechure 
* **Controller(ProductController)** layer accept pageSize , pageNumber and set a default pagesize and pageNumber
* **ServiceLayer(ProductService)** create a Pageable instance by PageRequest.of(pageNumber , pageSize) and then call the repository layer with the instance
* **Repository Layer** have default derived query that run execute sql 
```azure
select * from 
products 
limit 10, offset 0

```
### Sorting 

Paganation control how many record should retrieved

**Sotring** control the order in which those records are retrieved
```azure
SELECT *
FROM products
ORDER BY price ASC;
```
Spring data JPA provide the sort class .
```java
Sort sort = Sort.by("price").descending;
Sort sort = Sort.by("price").ascending;
```

**Sotring by muiltiple field**

```java
import org.springframework.data.domain.Sort;

Sort sort = Sort.by(
        Sort.Order.asc("categoty"),
        Sort.Order.desc("price")
);
```

#### multifield sorting in one endpoint 

Use a List<String> sort or MultivaluedMap<string String> or Pageable in api endpoint paramatart .
List and Multivalued make the freedoom to customize handling request paramente
from list collect the all sort parameter add make add them in a SORT.ORDER list and then make a multivalied Sort instance
```java
Sort sort = Sort.by(sortOrderList);
```
2nd option Pageable 
it wrapped sort and page in two page and sort instace
getSort() 
and them add somevalidation sort related ..
othe rwise just pass the pageable instace  in the repo ,jpa repo accepect the pageable directly

Pageable accept combined sorting and pagination more multi field sorted is possible very easily with the Pageable and this spring suggest way to handling request parameter .

### Filtering 
derived query help us to get the  filtered resultset

```java
import com.tarek.spring_boot_deep_drive..entity.entity.Product;

List<Prtoduct> LfindByCategory(String category);

Lista<Product> findByCompanyName(String companyName);

List<Product> findByPriceGreaterThan(BigDecimal price);

List<Product> findByNameContaining(String name);

List<Product>  findByNameContainingIgnoreCase(String name);
List<Product> findByPriceBetween(BigDecimal min , BigDecimal max);
```
#### Dynamic Filtering 
In real world filter combination will be anything .
Needs more and more derived query and manage the query is difficult
Solution is **JpaSpecificationExecutor**

### JPASpecificationExecutor 

JPASpecificationExecutor allows us build query dynamically

**Specification<T>** we need a entity based specification 
for creating predicate/method that helps latter in building a dynamic query.
In a criteria building class we implement a specification instance.
And then join all predicate dynamically based on request parameter.

## 03 Spring BootInternals 

### Event



## 04 Rest Api Engineering 

### Rest API foundation 
- Rest architectural principle 
- HTTP method and their semantics 
- https status code and correct usage 
- request and response dto
- Global exception handling 
- request validation and custom validator 


**Rest** stand for representational state transfer 
It's an architectural style for designing network based application

Server have one or many Resource State .(user1 ,user2, user3...., order1 , order2)
In rest api call server send a response as Representation of requested state .
In short rest api transfer a representation of a state of server.

State is a resource ... user , products , order 
api exposes those resources

**API endpoint** should be noun not verb .because method already tells about action
GET /api/users
POST /api/users
DELETE /api/user/1

### SIX REST Architectural Constraints 
1. Client -Server 
2. Stateless
3. Cacheable
4. Layered System 
5. Uniform Interface (consitance way to identify resource)
6. Code on Demand

### Lesson 2 
Method tells the server what kind of operation the client intends to perform

### HTTP methods

- GET 
- POST 
- PUT 
- PATCH 
- DELETE 
- HEAD 
- OPERATIONS

### Implementation of HTTP method 

#### OrderController 
- place order *POST  /api/order* with body
- get all Orders *GET  /api/order* 
- get an order *GET*  /api/order/id
- ful replace an order *PUT /api/order/id* with body
- partial update an order *PATCH api/order/id* with body 
- delete an order *DELETE api/order/id* no body


### Implementation of HTTP Methods

#### Order Resource

| HTTP Method | Endpoint                          | Purpose                                 |
|---|-----------------------------------|-----------------------------------------|
| POST | `/api/orders`                     | Create a new order                      |
| GET | `/api/orders`                     | Retrieve all orders                     |
| GET | `/api/orders/{id}`                | Retrieve a specific order               |
| PUT | `/api/orders/{id}`                | Fully replace an order                  |
| PATCH | `/api/orders/{id}/items/{itemId}` | Partially update an order item quantity |
| DELETE | `/api/orders/{id}`                | Delete an order                         |

#### Collection Retrieval Features

- Dynamic filtering using JPA Specifications
- Pagination using `Pageable` and `PageRequest`
- Multi-field sorting
- DTO-based response mapping
- Custom exception handling and global exception handling

## HTTP STATUS Code

*HTTP status codes are grouped into 5 categories*

| Range | Category                  |
|-------|---------------------------|
| 1xx   | `Informational`|
| 2xx | `Success` |
| 3xx |  `Redirection` |
| 4xx | `Client Error` |
|5xx | `Server Error`|

#### Success Status Code
*200 ok* &nbsp; The Request succeed Operation complete successfully

*201 Created*   &nbsp; A new Resource was successfully created

*202 Accepted* &nbsp; The server accepted the request for processing 
but processing isn't complete yet.

*204 No Content* &nbsp; The request succeeded but there is no 
response body

### Client Error Status Code(4xx) 

- `400 Bad Request`
<br> The server cannot process the request because the request is invalid or malformed
  - `invalid JSON`
  - `invalid pagination parameter`
  - `validation filaure` *Negative price* , *Negative Age* , 
  

- `401 unauthorized` 
<br> The request is not authenticated 
- `403 Forbidden`
<br> The request is authenticated but has not permission to access to resource
<br> user want to access this resource  `GET /api/admin/users`


- `404 Not Found `
<br> The requested resource does not exist  
- `405 Method Not Allowed`
<br> The HTTP method is not supported by the target resource
   - The resource `GET /api/users/{id}` but the request `POST /api/users/{id}`  .Resource exist but method isn't supported 


- `409 Conflict`
   - Registering an email that already exist 
   - Trying to purchase unavailable stock 
   - Attempting to cancel an already shipped order
- `415 Unsupported Media Type `


-  `422 Unprocessable Content `
-  `429 Too Many Requests `
### Server Error Status Code(5xx)

- `500 Internal Server Error `
- `502 Bad GateWay`
- `503 Service Unavilable`
- `504 GateWay TimeOut `


### Global Exception Handling & CustomException

Centralized exception management using Spring's `@RestControllerAdvice` and `@ExceptionHandler` to handle application-wide exceptions.

- Provides consistent error responses across REST API endpoints.
- Separates exception handling logic from business logic.
- Handles custom application exceptions and common HTTP exceptions.
- Returns meaningful error messages with appropriate HTTP status codes.
- Improves API consistency and maintainability.

*Spring Provides:*

- `@ExceptionHandler`
- `@ControllerAdvice`
- `@RestControllerAdvice`
- `@ResponseEntity`
- `@ProblemDetails`

#### @ExceptionHandler
It identifies a method that handles a particular exception.

```java
import com.tarek.spring_boot_deep_drive.customExpection.ResourceNotFountException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ExceptionHandler(ResourceNotFountException.class)
public ResponseEntity<String> handleNotFount(ResourceNotFountException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
}
```
This method handles ResourceNotFoundException .
Without `@ControllerAdvice` or `@RestControllerAdvice` it primarily handles exceptions raised within that class it belong.

 We need a class that can act as a centralized class of all class so that exception handling methods can handle any class's raised exception 

`@RestControllerAdvice` / `@ControllerAdvice` make makes a class centralized of all controller class .

```java
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandling {

    @ExceptionHandler(ResourceNotFountException.class)
    public ResponseEntity<String> handleNotFount(ResourceNotFountException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    } 
    
}
```
Now any controller class raised a ResourceNotFoundException it handle by this method of `GlobalExceptionHadling` class

#### Build A Professional Error Response 
Return a professional response instead of a String 
```json
{
  "timestamp" : "2026-12-12-12:30",
  "status" : 404,
  "error": "NOT Found",
  "message": "Product not found with id: 533",
  "Path": "/api/proudct/533"
}
```

To send this response we can create ApiError Dto or can use Spring Framework 6 induced `ProblemDetails` ,standardized HTTP method problem details format

What is `ProblemDetails`? 
It represents an HTTP API error in standardized structure

Example:

```json
{
  "type": "about-blank",
  "title": "Not Found",
  "status": 404,
  "details": "Product not found with with id: 533",
  "instance": "/api/products/533"
}
```
We can use custom properties
```json
{
  "type": "about-blank",
  "title": "Not Found",
  "status": 404,
  "details": "Product not found with with id: 533",
  "instance": "/api/products/533",
  "errorCode": "PRODUCT_NOT_FOUND"
}
```

### Custom Exception 
A custom exception is an exception class that we create our  to represent a specific error or exceptional condition in your application.

Java already provides built-in exceptions, such as:
- NullPointerException
- IllegalArgumentException
- IllegalStateException
- RuntimeException

But these exceptions are too generic .Not out application or business specific .
So for our application specific or business specific exception we handle by creating custom exception class 
- `ResourceNotFoundException`
- `InsufficientStockException`
- `EmailAlreadyFoundException`
- `DuplicateResourceFoundException`

#### Design a custom Exception 
- Create an abstract BusinessException class 
- Than create business specificException 
- Same way for first an Abstract class for ApplicationException , SecurityException , 


`BusinessException`
```java
public abstract class BusinessException extends RuntimeException{
    protected BusinessException(String message)
    {
        super(message);
    }
}

```
`ResourceNotFoundException`
```java
public class ResourceNotFoundException extends BusinessException{
    public ResourceNotFoundException(String message)
    {
        super(message);
    }
}
```
`EmailAlradyFoundException `

```java
import com.tarek.spring_boot_deep_drive.customExpection.BusinessException;

public class EmailAlreadyFoundException extends BusinessException {
    public EmailAlreadyFoundException(String message)
    {
        super(message);
    }
}

```



 

### DTO for Request and Response Validation

**DTO** stands for **Data Transfer Object**. Exposing JPA entities directly in controller endpoints introduces security risks (such as over-posting vulnerabilities) and tightly couples the API contract to the database schema.

Instead of exposing entities, we use separate Request and Response DTOs so only client-relevant fields cross the API boundary:

- **Request DTOs:** Define exact input fields accepted from the client and enforce validation rules at the controller layer using Jakarta Bean Validation (`@Valid`, `@NotBlank`, `@Email`, `@Positive`).
- **Response DTOs:** Shape outgoing payloads to hide sensitive or internal database columns (e.g., `passwordHash`, audit flags) and flatten nested entity relationships.
- **Java `record` Types:** Ideal for DTOs because they provide concise, immutable data carriers with built-in constructors, getters, `equals()`, and `hashCode()`.

#### Example

```java
// Request DTO with validation constraints
public record CreateUserRequest(
        @NotBlank(message = "Name is required") 
        String name,
        @Email(message = "Invalid email format")
         String email
         
) {}

// Response DTO exposing only safe client fields
public record UserResponse(
        Long id,
        String name,
        String email
) {}


```


### API Versioning

API versioning is a way to manage changes in an API without breaking existing clients.

As an application grows, sometimes we need to change the request or response structure, add new features, or modify existing API behavior. These changes may affect clients that are already using the API.

API versioning allows us to maintain multiple versions of an API so existing clients can continue using the older version while new clients use the updated one.

#### API Versioning Strategies

There are different ways to handle API versioning.

**1. URI Versioning**

The version is included in the URL.

```http
GET /api/v1/users
GET /api/v2/users
```

This is one of the simplest approaches. We can maintain separate controllers for different API versions.

```java
@RestController
@RequestMapping("/api/v1/users")
public class UserV1Controller {

    @GetMapping
    public String getUsers() {
        return "Users from V1";
    }
}
```

```java
@RestController
@RequestMapping("/api/v2/users")
public class UserV2Controller {

    @GetMapping
    public String getUsers() {
        return "Users from V2";
    }
}
```

**2. Request Parameter Versioning**

The version is passed as a query parameter.

```http
GET /api/users?version=1
GET /api/users?version=2
```

Spring MVC supports this using the `params` attribute of `@GetMapping`.

```java
@GetMapping(value = "/users", params = "version=1")
public String getUsersV1() {
    return "Users from V1";
}
```

**3. Custom Header Versioning**

The client sends the version through an HTTP header.

```http
GET /api/users
X-API-VERSION: 1
```

We can handle this using the `headers` attribute.

```java
@GetMapping(value = "/users", headers = "X-API-VERSION=1")
public String getUsersV1() {
    return "Users from V1";
}
```

**4. Media Type Versioning**

Here, the API version is specified through the `Accept` header using a custom media type.

```http
GET /api/users
Accept: application/vnd.company.v1+json
```

Spring MVC supports this through the `produces` attribute.

```java
@GetMapping(
    value = "/users",
    produces = "application/vnd.company.v1+json"
)
public String getUsersV1() {
    return "Users from V1";
}
```

#### Comparison

| Strategy | Version Location |
|---|---|
| URI Versioning | URL path |
| Request Parameter | Query parameter |
| Custom Header | HTTP header |
| Media Type | Accept header |

**Note:** URI versioning is straightforward to implement and understand. The other approaches keep the version outside the URL and use HTTP request information to identify the required API version.