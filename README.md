# Franchise Catalog API

RESTful API built with **Java 21**, **Spring Boot**, and **Hexagonal Architecture (Ports & Adapters)** to manage franchises, branches, and product inventory backed by **MySQL 8** and **Flyway** database migrations.

## Tech Stack

- **Language & Runtime:** Java 21
- **Framework:** Spring Boot 3.4.x (Spring Web, Spring Data JPA, Jakarta Validation)
- **Database & Migrations:** MySQL 8, Flyway
- **Documentation:** Springdoc OpenAPI / Swagger UI
- **Code Quality & Testing:** Spotless (Palantir Java Format), JUnit 5, Mockito, MockMvc, k6
- **Containerization:** Multi-stage `Dockerfile` (layered JAR) & Docker Compose

## Architecture

- **Hexagonal Architecture (`domain` / `application` / `infrastructure`):**
  - **`domain`:** Pure Java records (`Franchise`, `Branch`, `Product`), immutable state transitions (`withStock`, `addBranch`, `addProduct`, `removeProduct`), domain exceptions (`ResourceNotFoundException`), and outbound persistence ports (`FranchiseRepository`). Zero coupling to Spring or JPA.
  - **`application`:** Transactional use cases orchestrated in `FranchiseService` (`@Transactional` for writes and `@Transactional(readOnly = true)` for queries).
  - **`infrastructure`:** REST controllers (`FranchiseController`), Jakarta Bean Validation DTOs, `GlobalExceptionHandler`, `ResourceIdCodec`, JPA/Hibernate persistence adapters, Flyway migrations, and OpenAPI configuration.
- **Prefixed Public Identifiers:** Internal `UUID` keys are encoded at the HTTP boundary as `FR_<uuid>`, `BR_<uuid>`, and `PR_<uuid>` via `ResourceIdCodec` to make resource types explicit and prevent cross-entity ID mistakes.
- **Consistent JSON Contract:** All successful responses are wrapped in `{"result": ...}` using `SNAKE_CASE` property naming.

## Prerequisites

- **Docker** and **Docker Compose** (for running the full API + MySQL stack locally)
- **Java 21** (for running Maven wrapper commands directly on the host)


## Running with Docker

### Start the Stack

Build the layered Docker image and start both the **MySQL 8** database and the **Franchise Catalog API** containers in detached mode:

```bash
docker compose up -d --build
```

Flyway automatically applies the database schema migrations on startup before the API begins accepting traffic.

### Verify Everything Is Running

1. **Check container status** (both `app` and `mysql` should be `Up` / `healthy`):
   ```bash
   docker compose ps
   ```
   Expected output example:
   ```text
   NAME                            IMAGE                         STATUS                    PORTS
   franchise-catalog-api-app-1     franchise-catalog-api-app     Up 20 seconds             0.0.0.0:8080->8080/tcp
   franchise-catalog-api-mysql-1   mysql:8.0                     Up 25 seconds (healthy)   0.0.0.0:3306->3306/tcp
   ```

2. **Check application logs** to confirm Flyway migrations succeeded and Tomcat started on port `8080`:
   ```bash
   docker compose logs -f app
   ```
   Look for lines similar to:
   ```text
   Successfully applied 1 migration to schema `franchise_catalog`
   Started FranchiseCatalogApplication in 3.4 seconds
   ```

### Stop the Stack

To stop the containers while preserving MySQL data:
```bash
docker compose down
```

To stop the containers and remove database volumes (clean reset):
```bash
docker compose down -v
```


## Swagger UI

With the application running, open the interactive documentation in your browser:

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`


## API Endpoints Reference

Base URL: `http://localhost:8080/api/v1/franchises`

| Method | Endpoint | Description | Success Status |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/franchises` | Create a new franchise | `201 Created` |
| `POST` | `/api/v1/franchises/{franchiseId}/branches` | Add a branch to an existing franchise | `201 Created` |
| `POST` | `/api/v1/franchises/{franchiseId}/branches/{branchId}/products` | Add a product with initial stock to a branch | `201 Created` |
| `PATCH` | `/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock` | Partially update a product's stock | `200 OK` |
| `DELETE` | `/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}` | Delete a product from a branch | `200 OK` |
| `GET` | `/api/v1/franchises/{franchiseId}/max-stock-products` | Get the highest-stock product for each branch in a franchise | `200 OK` |
| `PATCH` | `/api/v1/franchises/{franchiseId}/name` | Update a franchise's name | `200 OK` |
| `PATCH` | `/api/v1/franchises/{franchiseId}/branches/{branchId}/name` | Update a branch's name | `200 OK` |
| `PATCH` | `/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/name` | Update a product's name | `200 OK` |
| `POST` | `/api/v1/franchises/{franchiseId}/branches/{branchId}/products/batch` | Add multiple products to a branch atomically | `201 Created` |


### 1. Create a Franchise

Registers a new franchise and returns its encoded public identifier (`FR_<uuid>`).

- **Endpoint:** `POST /api/v1/franchises`
- **Request:**
  ```bash
  curl -X POST http://localhost:8080/api/v1/franchises \
    -H "Content-Type: application/json" \
    -d '{
      "name": "Frisby"
    }'
  ```
- **Response (`201 Created`):**
  ```json
  {
    "result": {
      "id": "FR_550e8400-e29b-41d4-a716-446655440000",
      "name": "Frisby",
      "branches": []
    }
  }
  ```


### 2. Add a Branch to a Franchise

Creates a new branch linked to the specified franchise and returns its encoded identifier (`BR_<uuid>`).

- **Endpoint:** `POST /api/v1/franchises/{franchiseId}/branches`
- **Request:**
  ```bash
  curl -X POST http://localhost:8080/api/v1/franchises/FR_550e8400-e29b-41d4-a716-446655440000/branches \
    -H "Content-Type: application/json" \
    -d '{
      "name": "El Poblado"
    }'
  ```
- **Response (`201 Created`):**
  ```json
  {
    "result": {
      "id": "BR_7c9e6679-7425-40de-944b-e07fc1f90ae7",
      "name": "El Poblado",
      "products": []
    }
  }
  ```


### 3. Add a Product to a Branch

Adds a new product with a non-negative initial stock quantity (`stock >= 0`) to a branch and returns its encoded identifier (`PR_<uuid>`).

- **Endpoint:** `POST /api/v1/franchises/{franchiseId}/branches/{branchId}/products`
- **Request:**
  ```bash
  curl -X POST http://localhost:8080/api/v1/franchises/FR_550e8400-e29b-41d4-a716-446655440000/branches/BR_7c9e6679-7425-40de-944b-e07fc1f90ae7/products \
    -H "Content-Type: application/json" \
    -d '{
      "name": "Combo Chuleta",
      "stock": 50
    }'
  ```
- **Response (`201 Created`):**
  ```json
  {
    "result": {
      "id": "PR_9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d",
      "name": "Combo Chuleta",
      "stock": 50
    }
  }
  ```


### 4. Update Product Stock

Partially updates the available stock quantity of an existing product (`stock >= 0`) without modifying its name or identifier.

- **Endpoint:** `PATCH /api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock`
- **Request:**
  ```bash
  curl -X PATCH http://localhost:8080/api/v1/franchises/FR_550e8400-e29b-41d4-a716-446655440000/branches/BR_7c9e6679-7425-40de-944b-e07fc1f90ae7/products/PR_9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d/stock \
    -H "Content-Type: application/json" \
    -d '{
      "stock": 120
    }'
  ```
- **Response (`200 OK`):**
  ```json
  {
    "result": {
      "id": "PR_9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d",
      "name": "Combo Chuleta",
      "stock": 120,
      "message": "Product stock updated successfully"
    }
  }
  ```

### 5. Delete a Product from a Branch

Removes an existing product from the specified branch.

- **Endpoint:** `DELETE /api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}`
- **Request:**
  ```bash
  curl -X DELETE http://localhost:8080/api/v1/franchises/FR_550e8400-e29b-41d4-a716-446655440000/branches/BR_7c9e6679-7425-40de-944b-e07fc1f90ae7/products/PR_9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d
  ```
- **Response (`200 OK`):**
  ```json
  {
    "result": {
      "id": "PR_9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d",
      "message": "Product deleted successfully"
    }
  }
  ```


### 6. Get Max-Stock Product per Branch

Retrieves the product with the highest available stock for each branch belonging to the specified franchise.

- **Endpoint:** `GET /api/v1/franchises/{franchiseId}/max-stock-products`
- **Request:**
  ```bash
  curl http://localhost:8080/api/v1/franchises/FR_550e8400-e29b-41d4-a716-446655440000/max-stock-products
  ```
- **Response (`200 OK`):**
  ```json
  {
    "result": [
      {
        "branch": {
          "id": "BR_7c9e6679-7425-40de-944b-e07fc1f90ae7",
          "name": "El Poblado"
        },
        "product": {
          "id": "PR_9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d",
          "name": "Combo Chuleta",
          "stock": 120
        }
      }
    ]
  }
  ```
### 7. Update Franchise Name

Updates the name of an existing franchise without changing its identifier. Returns `409 Conflict` (or duplicate error) if another franchise already uses the same name.

- **Endpoint:** `PATCH /api/v1/franchises/{franchiseId}/name`
- **Request:**
  ```bash
  curl -X PATCH http://localhost:8080/api/v1/franchises/FR_4c2017c8-27f8-44c3-882a-cbb498994dd1/name \
    -H "Content-Type: application/json" \
    -d '{
      "name": "Franquicia Renovada"
    }'
- **Response (`200 OK`):**
  ```json
    {
        "result": {
            "id": "FR_4c2017c8-27f8-44c3-882a-cbb498994dd1",
            "name": "Franquicia Renovada"
        }
    }
  ```

### 8. Update Branch Name

Updates the name of an existing branch without changing its identifier or products.

- **Endpoint:** `PATCH /api/v1/franchises/{franchiseId}/branches/{branchId}/name`
- **Request:**
  ```bash
  curl -X PATCH http://localhost:8080/api/v1/franchises/FR_550e8400-e29b-41d4-a716-446655440000/branches/BR_7c9e6679-7425-40de-944b-e07fc1f90ae7/name \
    -H "Content-Type: application/json" \
    -d '{
      "name": "Sede Laureles"
    }'
    ```
- **Response:**
    ```
    {
        "result": {
            "id": "BR_7c9e6679-7425-40de-944b-e07fc1f90ae7",
            "name": "Sede Laureles",
        }
    }
    ```
### 9. Update Product Name

Updates the name of an existing product without changing its identifier or stock. Returns `409 Conflict` if another product in the same branch already uses that name.

- **Endpoint:** `PATCH /api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/name`
- **Request:**
  ```bash
  curl -X PATCH http://localhost:8080/api/v1/franchises/FR_550e8400-e29b-41d4-a716-446655440000/branches/BR_7c9e6679-7425-40de-944b-e07fc1f90ae7/products/PR_9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d/name \
    -H "Content-Type: application/json" \
    -d '{
      "name": "Combo Especial"
    }'
    ```
- **Response:**
    ```
    {
        "result": {
            "id": "PR_9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d",
            "name": "Combo Especial",
            "stock": 50
        }
    }
    ```

### 10. Add Products in Batch

Adds multiple products with initial stock (`stock >= 0`) to an existing branch in a single atomic transaction. Returns `409 Conflict` (and rolls back the entire batch) if the payload contains duplicate names or any name that already exists in the branch.

- **Endpoint:** `POST /api/v1/franchises/{franchiseId}/branches/{branchId}/products/batch`
- **Request:**
  ```bash
  curl -X POST http://localhost:8080/api/v1/franchises/FR_550e8400-e29b-41d4-a716-446655440000/branches/BR_7c9e6679-7425-40de-944b-e07fc1f90ae7/products/batch \
    -H "Content-Type: application/json" \
    -d '{
      "products": [
        { "name": "Combo Chuleta", "stock": 25 },
        { "name": "Gaseosa", "stock": 100 }
      ]
    }'
    ```

- **Response:**
    ```
        {
            "result": [
                {
                "id": "PR_9b1deb4d-3b7d-4bad-9bdd-2b0d7b3dcb6d",
                "name": "Combo Chuleta",
                "stock": 25
                },
                {
                "id": "PR_a2c3d4e5-6f7a-4b8c-9d0e-1f2a3b4c5d6e",
                "name": "Gaseosa",
                "stock": 100
                }
            ]
        }
    ```

### Error Responses

All validation errors, malformed resource IDs, and missing resources are handled centrally by `GlobalExceptionHandler`:

- **`400 Bad Request`** — Invalid request payload (blank name, negative stock) or invalid resource ID prefix/UUID format.
- **`404 Not Found`** — Target franchise, branch, or product does not exist.
- **`500 Internal Server Error`** — Unexpected server-side error.

Example `404 Not Found` response:
```json
{
  "error": "Not Found",
  "message": "Product not found",
}
```


## Testing & Code Formatting

### Unit & Controller Tests

Run the full JUnit 5 test suite (domain, application service, and `MockMvc` web controller tests):

```bash
./mvnw test
```

### Code Formatting (Spotless)

This project enforces consistent Java formatting using **Spotless** (Palantir Java Format).

- **Check formatting** (also executed automatically in CI):
  ```bash
  ./mvnw spotless:check
  ```
- **Auto-format all source and test files:**
  ```bash
  ./mvnw spotless:apply
  ```

## Environment Variables

| Variable | Description | Default (Local) |
| :--- | :--- | :--- |
| `SPRING_DATASOURCE_URL` | JDBC connection URL for MySQL | `jdbc:mysql://localhost:3306/franchise_catalog` |
| `SPRING_DATASOURCE_USERNAME` | MySQL database username | `franchise_user` |
| `SPRING_DATASOURCE_PASSWORD` | MySQL database password | `franchise_pass` |
| `SERVER_PORT` | HTTP port exposed by Spring Boot | `8080` |

## AWS Deployment (Terraform)

I added a Terraform setup under `terraform/` to spin up the whole environment in AWS without doing manual console configuration:

- **EC2 (`t3.micro`, Amazon Linux 2023):** runs the Docker container on port `80`.
- **RDS MySQL 8.0 (`db.t4g.micro`):** database instance (`franchise-catalog-tf-db`).
- **Security Groups:** `franchise-ec2-tf-sg` and `franchise-rds-tf-sg`.
- **Bootstrap (`user_data.sh`):** installs Docker and Git, sets up 2 GB of swap (needed for the Maven build inside `t3.micro`), clones `main`, builds the image, and starts the API pointing to RDS.

### How to run it

```bash
cd terraform
terraform init
terraform plan -var="db_password=YOUR_DB_PASSWORD"
terraform apply -var="db_password=YOUR_DB_PASSWORD" -auto-approve
```

At the end of the apply, Terraform prints swagger_ui_url, api_base_url, and rds_endpoint. Give it a couple of minutes after EC2 comes up so user_data.sh finishes building the container.

### E2E Verification on AWS

| Step | Method | Endpoint | Payload | Expected / Actual Result |
|---|---|---|---|---|
| 1 | `POST` | `/api/v1/franchises` | `{"name": "Exito E2E"}` | Created franchise `FR_bf0be0d8-39c0-46d4-a2af-9dcdf5ac95d1` |
| 2 | `POST` | `/api/v1/franchises/{franchiseId}/branches` | `{"name": "Sede Belen"}` | Created branch `BR_3e1d8af9-1303-4eb5-917c-c031ecd8fba3` |
| 3 | `POST` | `/api/v1/franchises/{franchiseId}/branches/{branchId}/products` | `{"name": "Combo Especial", "stock": 10}` | Created product `PR_baccfec3-74ab-467c-823e-afb98c3c2a20` with stock `10` |
| 4 | `PATCH` | `/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock` | `{"stock": 50}` | `"Product stock updated successfully"` (stock set to `50`) |
| 5 | `GET` | `/api/v1/franchises/{franchiseId}/max-stock-products` | — | Returned `Combo Especial` (stock `50`) under `Sede Belen` |
| 6 | `DELETE` | `/api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}` | — | `"Product deleted successfully"` |

### Tear down
Once I finished testing, I tore everything down to avoid keeping RDS and EC2 billing unnecessarily:

```bash
terraform destroy -var="db_password=YOUR_DB_PASSWORD" -auto-approve
```

## Questions, Issues & Contact

If you have any questions about the architecture, API contracts, or setup, or if you find a bug:

- **GitHub Issues:** Open an issue in the repository with steps to reproduce, expected behavior, and logs if applicable.
- **Direct Contact:** Reach out to **Deiwin Monsalve** at [deiwin1987@gmail.com](mailto:deiwin1987@gmail.com).