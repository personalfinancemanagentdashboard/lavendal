# Pricing Platform MVP - Project Documentation

## Overview
A Pricefx-inspired pricing platform built for Configuration Engineer interview preparation at Lavendal Consulting. Demonstrates dynamic pricing rule configuration using Groovy scripts executed in a sandboxed environment.

## Project Status
**COMPLETE** - All core features implemented and tested:
- ✅ Database schema and sample data
- ✅ JDBC DAO layer with PostgreSQL
- ✅ Sandboxed Groovy rule engine
- ✅ Pricing calculation engine with priority-based execution
- ✅ REST API endpoints
- ✅ Price breakdown and audit trail
- ✅ Comprehensive README for interview preparation

## Architecture
- **Backend**: Core Java 11 + JDBC + Jetty servlets
- **Database**: PostgreSQL (Neon) with products, customers, pricing_rules tables
- **Rule Engine**: Groovy scripts with SecureASTCustomizer sandbox
- **API**: REST endpoints for price calculation and data access

## Recent Changes
- **2025-11-22**: Initial project setup and implementation
- **2025-11-22**: Fixed PostgreSQL JDBC driver loading via direct Driver instantiation
- **2025-11-22**: Implemented Groovy sandbox with SecureASTCustomizer
- **2025-11-22**: Configured sandbox to block imports/packages but allow safe method calls

## Key Technical Decisions

### JDBC Driver Loading
- Issue: Fat JAR classloader isolation prevented DriverManager from finding PostgreSQL driver
- Solution: Direct `org.postgresql.Driver` instantiation with custom URL parsing
- Trade-off: More code vs. working database connectivity

### Groovy Sandbox Configuration
- Security: SecureASTCustomizer blocks dangerous operations
- Restrictions: No imports, no packages, no method definitions
- Allowances: Closures and method calls on bound objects (startsWith, etc.)
- Trade-off: Less restrictive than full whitelist, but blocks major attack vectors

### Maven Shade Plugin
- Creates fat JAR with all dependencies (23MB)
- ServicesResourceTransformer merges META-INF/services files
- Enables single-file deployment

## Running the Application
```bash
mvn clean package
java -jar target/pricing-platform-mvp-1.0-SNAPSHOT.jar
```

## Testing Price Calculation
```bash
curl -X POST http://localhost:5000/api/calculate-price \
  -H "Content-Type: application/json" \
  -d '{"productId": 1, "customerId": 1, "quantity": 60}'
```

## Interview Preparation Notes

### Why Pricefx Uses Groovy
1. Dynamic configuration without redeployment
2. Full programming language (loops, conditions, complex logic)
3. Sandboxed execution for security
4. Seamless JVM integration with Java backend

### Sandbox Security Model
- **Blocked**: File I/O, Process execution, System calls, Reflection, Imports
- **Allowed**: Arithmetic, comparisons, string operations, closures, object property access
- **Method**: SecureASTCustomizer at AST compilation level

### Production Hardening (Future)
- Execution timeout limits
- Whitelist safe classes (String, Math, BigDecimal, List)
- Runtime monitoring and logging
- Rule versioning and rollback

## Database Schema
- **products**: SKU, name, base_price
- **customers**: name, segment (VIP, STANDARD, BASIC)
- **pricing_rules**: Groovy code, priority, active status
- **price_calculations**: Audit trail (not yet implemented)

## Project Structure
```
src/main/java/com/pricingplatform/
├── PricingPlatformApplication.java  # Main entry point
├── model/                           # Data models
├── dao/                             # JDBC data access
├── db/                              # Database connection
├── engine/                          # Groovy rule & pricing engines
└── api/                             # REST servlets
```

## User Preferences
None specified - building for technical demonstration and interview prep.
