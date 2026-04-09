# వెంకటసాయి సీడ్స్ & జనరల్ స్టోర్స్
# Venkata Sai Seeds & General Stores — Digital Billing System

> Replaces the manual paper billing system at R.T.C. Bus Stand,  
> Tiruvuru, NTR District – 521235.  
> Handles **600–700 bills/day** during peak season.

---

## Project Structure

```
seeds-billing/
├── pom.xml
└── src/main/java/com/venkataSai/seeds/
    ├── SeedsBillingApplication.java
    ├── config/
    │   └── WebConfig.java                   # CORS + Jackson date config
    ├── controller/
    │   ├── ProductController.java            # Product CRUD APIs
    │   └── BillingController.java            # Bill creation + reports
    ├── service/
    │   ├── ProductService.java               # Product business logic
    │   └── BillingService.java               # Core billing engine
    ├── repository/
    │   ├── ProductRepository.java
    │   ├── BillRepository.java
    │   └── InvoiceSequenceRepository.java
    ├── model/
    │   ├── Product.java                      # Seed/fertilizer product
    │   ├── Bill.java                         # Sales bill header
    │   ├── BillItem.java                     # Line items in a bill
    │   └── InvoiceSequence.java              # Auto invoice numbering
    ├── dto/
    │   ├── ProductRequestDto.java
    │   ├── ProductResponseDto.java
    │   ├── BillRequestDto.java
    │   ├── BillResponseDto.java
    │   ├── BillItemRequestDto.java
    │   ├── BillItemResponseDto.java
    │   ├── DailyReportDto.java
    │   └── ApiResponse.java                  # Standard response wrapper
    ├── enums/
    │   ├── CustomerType.java                 # FARMER | DEALER
    │   └── PaymentType.java                  # CASH | CREDIT
    └── exception/
        ├── ResourceNotFoundException.java
        ├── BusinessException.java
        └── GlobalExceptionHandler.java
```

---

## Prerequisites

| Requirement | Version |
|-------------|---------|
| Java        | 17+     |
| Maven       | 3.8+    |
| PostgreSQL  | 14+     |

---

## Database Setup

```sql
-- Run in psql or pgAdmin
CREATE DATABASE seeds_billing_db
  WITH ENCODING = 'UTF8'
  LC_COLLATE = 'en_US.UTF-8'
  LC_CTYPE = 'en_US.UTF-8';

-- Create user (optional)
CREATE USER seeds_user WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE seeds_billing_db TO seeds_user;
```

> **UTF-8 encoding** is required for Telugu product names.

---

## Configuration

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/seeds_billing_db
spring.datasource.username=postgres
spring.datasource.password=your_password_here

app.gst.rate=18.0
app.invoice.prefix=VSS
```

> **Tables are auto-created** by Hibernate on first run (`ddl-auto=update`).  
> No SQL scripts needed.

---

## Running the Application

```bash
# Clone / navigate to project
cd seeds-billing

# Build and run
mvn spring-boot:run

# Or build JAR and run
mvn clean package
java -jar target/seeds-billing-1.0.0.jar
```

Application starts at: **http://localhost:8080/api**

---

## API Reference

### Products — `/api/products`

| Method   | Endpoint                         | Description              |
|----------|----------------------------------|--------------------------|
| `POST`   | `/api/products`                  | Add new product          |
| `GET`    | `/api/products`                  | List all products        |
| `GET`    | `/api/products/{id}`             | Get product by ID        |
| `GET`    | `/api/products/search?q=paddy`   | Search (English/Telugu)  |
| `PUT`    | `/api/products/{id}`             | Update product           |
| `PATCH`  | `/api/products/{id}/stock?quantity=500` | Update stock only |
| `DELETE` | `/api/products/{id}`             | Delete (soft delete)     |

### Billing — `/api/bills`

| Method | Endpoint                              | Description                     |
|--------|---------------------------------------|---------------------------------|
| `POST` | `/api/bills`                          | Create bill (atomic transaction)|
| `GET`  | `/api/bills/{id}`                     | Get bill by ID                  |
| `GET`  | `/api/bills/invoice/{invoiceNumber}`  | Get by invoice number           |
| `GET`  | `/api/bills/date/2024-04-09`          | All bills on a date             |
| `GET`  | `/api/bills/customer/{mobile}`        | Customer purchase history       |
| `GET`  | `/api/bills/report/daily`             | Today's report                  |
| `GET`  | `/api/bills/report/daily?date=...`    | Report for specific date        |

---

## Sample Requests

### Create Product
```json
POST /api/products
{
  "englishName": "Paddy Seeds BPT 5204",
  "teluguName": "వరి విత్తనాలు BPT 5204",
  "lotNo": "0811",
  "variety": "BPT 5204",
  "companyName": "Mahyco",
  "sellingPrice": 800.00,
  "stockQuantity": 500
}
```

### Create Bill — Farmer (Cash, No GST)
```json
POST /api/bills
{
  "customerName": "రంగారావు",
  "village": "తిరువూరు",
  "mobileNumber": "9876543210",
  "customerType": "FARMER",
  "paymentType": "CASH",
  "items": [
    { "productId": 1, "quantity": 47 }
  ]
}
```

**Response:**
```json
{
  "success": true,
  "message": "Bill created successfully. Invoice: VSS-2024-000001",
  "data": {
    "id": 1,
    "invoiceNumber": "VSS-2024-000001",
    "customerName": "రంగారావు",
    "village": "తిరువూరు",
    "customerType": "FARMER",
    "paymentType": "CASH",
    "billDate": "2024-04-09",
    "subTotal": 37600.00,
    "gstAmount": 0.00,
    "totalAmount": 37600.00,
    "items": [
      {
        "productEnglishName": "Paddy Seeds BPT 5204",
        "productTeluguName": "వరి విత్తనాలు BPT 5204",
        "companyName": "Mahyco",
        "lotNo": "0811",
        "quantity": 47,
        "price": 800.00,
        "total": 37600.00
      }
    ]
  }
}
```

### Create Bill — Dealer (with GST 18%)
```json
POST /api/bills
{
  "customerName": "Srinivas Seeds Pvt Ltd",
  "village": "Vijayawada",
  "mobileNumber": "9988776655",
  "customerType": "DEALER",
  "gstNumber": "37AABCS1234A1Z5",
  "paymentType": "CASH",
  "items": [
    { "productId": 1, "quantity": 200 },
    { "productId": 2, "quantity": 150 }
  ]
}
```

### Daily Report
```json
GET /api/bills/report/daily

Response:
{
  "reportDate": "2024-04-09",
  "totalBills": 312,
  "totalSales": 248600.00,
  "totalGst": 12400.00,
  "farmerSales": 180200.00,
  "dealerSales": 68400.00,
  "netSalesExcludingGst": 236200.00
}
```

---

## Business Logic Summary

| Rule | Implementation |
|------|---------------|
| GST 18% | Applied ONLY for `DEALER` customers |
| GST for farmers | Always `Rs. 0.00` |
| Stock reduction | Atomic — all items checked BEFORE any deduction |
| Insufficient stock | Entire bill rolled back (`@Transactional`) |
| Invoice number | `VSS-YYYY-000001`, unique per year, concurrent-safe |
| Price snapshot | Billing price frozen at time of sale |
| Soft delete | Products never hard-deleted (old bills stay valid) |
| Telugu support | UTF-8 in both DB and application |

---

## Invoice Number Format

```
VSS - 2024 - 000001
 │      │       │
 │      │       └── 6-digit sequence (resets each year)
 │      └────────── Calendar year
 └───────────────── Shop prefix (Venkata Sai Seeds)
```

---

## Future Enhancements (Roadmap)

- [ ] Thermal receipt printing (80mm printer support)
- [ ] Daily / monthly PDF reports
- [ ] SMS notification for credit customers
- [ ] Stock low-level alerts
- [ ] Telugu UI (React / Android app)
- [ ] Offline-first Android app for rural areas
- [ ] Barcode scanning for product lookup
- [ ] WhatsApp bill sharing

---

## Postman Collection

Import `docs/VenkataSai_Seeds_Postman_Collection.json` into Postman.  
Set environment variable `baseUrl = http://localhost:8080/api`.

---

*Built for Venkata Sai Seeds & General Stores, Tiruvuru, NTR District.*  
*Seed License: KRI/13/JDA/SD/2015/4085*
