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

| HTTP Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/orders` | Create a new order |
| GET | `/api/orders` | Retrieve all orders |
| GET | `/api/orders/{id}` | Retrieve a specific order |
| PUT | `/api/orders/{id}` | Fully replace an order |
| PATCH | `/api/orders/{id}` | Partially update an order |
| DELETE | `/api/orders/{id}` | Delete an order |

#### Collection Retrieval Features

- Dynamic filtering using JPA Specifications
- Pagination using `Pageable` and `PageRequest`
- Multi-field sorting
- DTO-based response mapping
- Custom exception handling and global exception handling