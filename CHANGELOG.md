# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]
## [1.2.0] - 2026-12-17

### Added
- Added **Flyway** (`V1__init.sql`) for database schema migrations and `FranchiseCatalogIntegrationTest` with **Testcontainers** (`mysql:8.0`) to validate persistence and atomic batch rollbacks.

### Changed
- Switched Hibernate to `ddl-auto=validate` and updated `README.md` with Testcontainers and Docker execution instructions.
- Aligned OpenAPI / Swagger metadata version with `1.3.0`.
- Updated the AWS Terraform deployment guide in `README.md` to document configuring `db_password` via the `TF_VAR_db_password` environment variable.


## [1.2.0] - 2026-12-16

### Added
- Added `POST /api/v1/franchises/{franchiseId}/branches/{branchId}/products/batch` endpoint to add multiple products with duplicate validation (within the batch and against existing branch products).
- Added `PATCH /api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/name` endpoint to rename an existing product, including duplicate name validation within the branch.
- Added `PATCH /api/v1/franchises/{franchiseId}/branches/{branchId}/name` endpoint to rename an existing branch.
- Added `PATCH /api/v1/franchises/{franchiseId}/name` endpoint to rename an existing franchise, including duplicate name validation.
- Added the AWS deployment guide with Terraform (`init`, `plan`, `apply`, `destroy`)


## [1.1.0] - 2026-12-16

### Added
- **Terraform IaC:** Added `terraform/` configuration (`main.tf`, `variables.tf`, `outputs.tf`, `user_data.sh`) to provision AWS Security Groups, RDS MySQL 8.0 (`db.t4g.micro`), and EC2 (`t3.micro`).
- **Automated Deployment:** Configured `user_data.sh` to install Docker, set up 2 GB swap, build the image, and run the container connected to RDS.
- **`.gitignore`:** Excluded local and sensitive Terraform files (`.terraform/`, `*.tfstate*`, `*.tfvars`).


## [1.0.0] - 16 May 2026

### Added
- **Hexagonal Architecture Scaffolding:** Structured `domain`, `application`, and `infrastructure` layers with immutable domain records (`Franchise`, `Branch`, `Product`) and repository port abstractions.
- **Database Persistence & Migrations:** Configured MySQL 8 integration with Spring Data JPA adapters and Flyway schema migrations.
- **Public Resource ID Codec:** Implemented `ResourceIdCodec` encoding internal UUIDs with domain prefixes (`FR_`, `BR_`, `PR_`).
- **Franchise Management (`POST /api/v1/franchises`):** Endpoint to register new franchises with request validation.
- **Branch Management (`POST /api/v1/franchises/{franchiseId}/branches`):** Endpoint to add branches to an existing franchise.
- **Product Management (`POST /api/v1/franchises/{franchiseId}/branches/{branchId}/products`):** Endpoint to add products with non-negative initial stock to a branch.
- **Product Deletion (`DELETE /api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}`):** Endpoint to remove a product from a branch with confirmation response.
- **Product Stock Partial Update (`PATCH /api/v1/franchises/{franchiseId}/branches/{branchId}/products/{productId}/stock`):** Immutable domain stock updates (`Product.withStock`) with `@NotNull` / `@Min(0)` validation and `ProductStockUpdatedResponse`.
- **Top-Stock Product Query (`GET /api/v1/franchises/{franchiseId}/max-stock-products`):** Endpoint returning the product with the highest stock per branch for a given franchise.
- **Global Exception Handling:** Standardized JSON error mapping for validation errors (`400`), missing resources (`404`), malformed IDs (`400`), and unexpected failures (`500`).
- **OpenAPI / Swagger Documentation:** Configured Springdoc OpenAPI metadata (`Franchise Catalog API v1.0.0`) and schema/operation descriptions.
- **Containerization & Testing:** Multi-stage layered `Dockerfile`, `docker-compose.yml` for local MySQL + API orchestration, unit/MockMvc test suites, and k6 E2E load verification scripts.

### Fixed
- Updated Maven Wrapper distribution URL to `3.9.9` to ensure reproducible builds in clean CI runners and Docker environments.
