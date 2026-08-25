# product-grpc-service

This module is the product catalog gRPC service for the DynamoDB example architecture.

## What it is

`product-grpc-service` is a Spring Boot application that exposes product catalog operations over gRPC. It owns the canonical product records and serves them from DynamoDB.

The service listens on port `50053` and is called by the GraphQL gateway when a product catalog query or mutation is needed.

## What it solves

This service solves the problem of keeping product catalog data separated from the gateway and the UI layer.

It handles:

- getting a single product by ID
- listing products by ID set
- listing all available products
- creating or updating product records
- deleting products

This keeps catalog management discoverable and reusable while allowing the GraphQL layer to focus on composition and user-facing API concerns.

## Typical responsibilities

The product service is responsible for:

- product catalog persistence in DynamoDB
- product lookup and filtering
- maintaining the canonical source of product metadata like name, description, and price

## Key classes

- `ProductGrpcEndpoint` — gRPC handler for the product API
- `ProductService` — catalog business logic
- `ProductRepository` — DynamoDB repository for product records

## Local usage

```bash
mvn spring-boot:run
```

This service is part of the same multi-service architecture as the customer, order, payment, and inventory gRPC services.
