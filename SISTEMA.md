# Codexly — Referencia Técnica del Sistema

## Tabla de Contenidos

1. [Visión General](#1-visión-general)
2. [Patrones Comunes](#2-patrones-comunes)
3. [Seguridad](#3-seguridad)
4. [Sistema de Eventos](#4-sistema-de-eventos)
5. [Módulos](#5-módulos)
   - [IAM — Identidad y Acceso](#51-iam--identidad-y-acceso)
   - [Catalog — Catálogo de Productos](#52-catalog--catálogo-de-productos)
   - [Sales — Ventas](#53-sales--ventas)
   - [Inventory — Inventario](#54-inventory--inventario)
   - [CRM — Clientes](#55-crm--clientes)
   - [Payment — Pagos](#56-payment--pagos)
   - [Billing — Facturación](#57-billing--facturación)
   - [Accounting — Contabilidad](#58-accounting--contabilidad)
   - [Procurement — Compras](#59-procurement--compras)
   - [Logistics — Logística](#510-logistics--logística)
   - [Commission — Comisiones](#511-commission--comisiones)
   - [Returns — Devoluciones](#512-returns--devoluciones)
   - [Notification — Notificaciones](#513-notification--notificaciones)
   - [System — Sistema](#514-system--sistema)
   - [Treasury — Tesorería](#515-treasury--tesorería)
   - [Reporting — Reportes](#516-reporting--reportes)
6. [Flujos de Negocio End-to-End](#6-flujos-de-negocio-end-to-end)
7. [Base de Datos](#7-base-de-datos)
8. [Configuración y Despliegue](#8-configuración-y-despliegue)

---

## 1. Visión General

**Codexly** es una API REST de mini-ERP construida con Spring Boot 4.0 / Java 25, orientada al mercado colombiano. Cubre el ciclo completo order-to-cash:

```
Cliente → Pedido → Factura → Pago → Despacho → Comisión → Contabilidad
```

**Stack técnico:**

| Componente | Tecnología |
|---|---|
| Lenguaje | Java 25 con Virtual Threads |
| Framework | Spring Boot 4.0.2 |
| Base de datos | PostgreSQL 17.8 (schema `codexly`) |
| Autenticación | JWT HMAC-SHA256 (JJWT 0.11.5) |
| Mapeo | MapStruct 1.5.5 + Lombok |
| Eventos | Spring `ApplicationEventPublisher` + `@Async` |

**16 módulos** organizados por prefijo de tabla:

| Prefijo | Módulo | Directorio |
|---|---|---|
| `ac_` | accounting | `accounting/` |
| `bi_` | billing | `billing/` |
| `ca_` | catalog | `catalog/` |
| `co_` | commission | `commission/` |
| `cr_` | crm | `crm/` |
| `ia_` | iam | `iam/` |
| `in_` | inventory | `inventory/` |
| `lo_` | logistics | `logistics/` |
| `no_` | notification | `notification/` |
| `pa_` | payment | `payment/` |
| `pu_` | procurement | `procurement/` |
| `re_` | returns | `returns/` |
| `rp_` | reporting | `reporting/` |
| `sa_` | sales | `sales/` |
| `sy_` | system | `system/` |
| `te_` | treasury | `treasury/` |

---

## 2. Patrones Comunes

### ResponseDto

Todos los endpoints retornan:

```json
{
  "serviceName": "OrderController",
  "methodName": "create",
  "message": null,
  "code": 201,
  "data": { ... }
}
```

### BaseEntity

Todas las entidades que extienden `BaseEntity` incluyen:

| Campo | Tipo | Notas |
|---|---|---|
| `id` | UUID | Generado automáticamente, inmutable |
| `createdAt` | OffsetDateTime | Automático, inmutable |
| `updatedAt` | OffsetDateTime | Actualizado automáticamente |
| `createdBy` | UUID | ID del usuario que creó |
| `updatedBy` | UUID | ID del último usuario que modificó |
| `isActive` | Boolean | Soft-delete, default `true` |

### PageDto (respuestas paginadas)

```json
{
  "content": [...],
  "page": 0,
  "size": 20,
  "totalElements": 150,
  "totalPages": 8,
  "last": false
}
```

### Excepciones → HTTP Status

| Excepción | Status |
|---|---|
| `NotFoundException` | 404 |
| `BadRequestException` | 400 |
| `ConflictException` | 409 |
| `UnauthorizedException` | 401 |
| `ForbiddenException` | 403 |
| `JwtExpiredException` | 401 |
| `InternalErrorException` | 500 |

### Convenciones de endpoints

```
/{módulo}/{recurso}[/{id}][/{sub-recurso}][/{acción}]
```

- `GET` → consultar (200)
- `POST` → crear (201) o ejecutar acción (200)
- `PUT` → reemplazar completo (200)
- `PATCH` → actualización parcial / cambio de estado (200)
- `DELETE` → soft-delete via `isActive=false` (200)

---

## 3. Seguridad

### JWT

Dos tipos de token configurados en `application.yaml`:

| Propiedad | Descripción |
|---|---|
| `codexly.authentication.jwt.internalSecret` | Clave HMAC para tokens internos |
| `codexly.authentication.jwt.internalExpiration` | TTL en segundos (ej. 28800 = 8h) |
| `codexly.authentication.jwt.externalSecret` | Clave HMAC para tokens de apps móviles |
| `codexly.authentication.jwt.externalExpiration` | TTL externo (ej. 3600 = 1h) |
| `codexly.authentication.jwt.externalRefreshExpiration` | TTL refresh token (ej. 604800 = 7d) |

**Claims del token:** `sub` (userId UUID), `username`, `roles` (lista de nombres).

### Flujo de autenticación

1. `POST /iam/sign-in` → AuthService valida credenciales (bcrypt)
2. Crea `IaSessionEntity` con hash del token, IP, user-agent
3. Retorna `JwtDto` (accessToken + refreshToken + tipo "Bearer")
4. El cliente envía `Authorization: Bearer <token>` en cada request
5. El filtro JWT extrae claims, valida firma y expiración, carga el `SecurityContext`

### Permisos (RBAC)

- Los permisos se definen como tuplas `(path, method)` asociadas a roles
- Ejemplo: rol "SELLER" tiene permiso `POST /sales/orders`
- `IaPermissionEntity` almacena la configuración
- Si el usuario no tiene un rol con permiso coincidente → 403

### Rutas públicas

Configuradas en `codexly.security.publicPaths` (YAML). Actualmente:

```
POST  /iam/sign-in
POST  /iam/sign-up
POST  /iam/activate
POST  /iam/resend-otp
POST  /iam/refresh-token
POST  /iam/password-recovery
PATCH /iam/change-password
GET   /notifications/stream/**
POST  /logistics/shipments/webhook
```

---

## 4. Sistema de Eventos

Codexly usa `ApplicationEventPublisher` de Spring con listeners `@Async` para desacoplar módulos.

### Eventos publicados

| Evento | Publicado por | Payload |
|---|---|---|
| `OrderStatusChangedEvent` | `OrderService.updateStatus()` | orderId, customerId, fromStatus, toStatus |
| `PaymentCompletedEvent` | `WebhookService.handlePaymentCompleted()` | orderId, customerId, transactionId, amount |
| `RefundApprovedEvent` | `RefundService.updateStatus()` (→ APPROVED) | refundId, orderId, transactionId, amount |

### Listeners por evento

**`OrderStatusChangedEvent`:**

| Listener | Condición | Acción |
|---|---|---|
| `LogisticsEventListener` | toStatus = `CONFIRMED` | Crea `FulfillmentOrder` por bodega |
| `BillingEventListener` | toStatus = `COMPLETED` | Crea factura automáticamente |
| `AccountingEventListener` | toStatus = `COMPLETED` | Asiento DR:CxC / CR:Ventas + IVA |
| `CommissionEventListener` | toStatus = `COMPLETED` | Calcula comisión del vendedor |
| `ReturnCommissionListener` | toStatus = `RETURNED` | Revierte comisión del período actual |
| `DomainEventListener` (notifications) | Siempre | Envía notificación al cliente |

**`PaymentCompletedEvent`:**

| Listener | Acción |
|---|---|
| `BillingEventListener` | Actualiza `paidAmount` y status en factura |
| `AccountingEventListener` | Asiento DR:Caja / CR:CxC |
| `DomainEventListener` | Notificación de pago confirmado |

**`RefundApprovedEvent`:**

| Listener | Acción |
|---|---|
| `AccountingEventListener` | Asiento DR:CxC / CR:Caja (salida de efectivo) |

### Reglas de los listeners

- Todos son `@Async @EventListener @Transactional`
- Cada listener hace su propio try/catch — un fallo no rompe el flujo principal
- Idempotencia: verifican si la acción ya se realizó antes de ejecutar (ej. si la factura ya existe, no crea otra)

---

## 5. Módulos

---

### 5.1 IAM — Identidad y Acceso

**Propósito:** Autenticación, autorización RBAC, gestión de usuarios, sesiones y auditoría.

#### Entidades

| Entidad | Tabla | Campos clave |
|---|---|---|
| `IaUserEntity` | `ia_users` | staffId (FK), username (único), password (bcrypt), status |
| `IaStaffEntity` | `ia_staff` | firstName, lastName, email (único), phone (único), documentType, documentNumber |
| `IaRoleEntity` | `ia_roles` | name (único), description |
| `IaPermissionEntity` | `ia_permissions` | roleId (FK), path, method |
| `IaUserRoleEntity` | `ia_user_roles` | userId (FK), roleId (FK) |
| `IaSessionEntity` | `ia_sessions` | userId, refreshToken (único), ipAddress, userAgent, expiresAt, revoked |
| `IaOtpEntity` | `ia_otp` | email (único), code, expiresAt, attempts |
| `IaAuditLogEntity` | `ia_audit_logs` | userId, entity, entityId, action, oldValue, newValue |

#### Endpoints

| Método | Path | Descripción |
|---|---|---|
| POST | `/iam/sign-in` | Login (retorna JWT) |
| POST | `/iam/sign-up` | Registro de nuevo usuario |
| POST | `/iam/activate` | Activar cuenta con OTP |
| POST | `/iam/password-recovery` | Solicitar reset de contraseña |
| PATCH | `/iam/change-password` | Cambiar contraseña (autenticado) |
| POST | `/iam/resend-otp` | Reenviar OTP |
| POST | `/iam/refresh-token` | Renovar JWT con refresh token |
| GET | `/iam/users/me` | Usuario actual |
| GET | `/iam/users/{id}` | Usuario por ID |
| PUT | `/iam/users/{userId}/roles` | Asignar roles |
| DELETE | `/iam/users/{userId}/roles/{roleId}` | Quitar rol |
| GET/POST/PUT/DELETE | `/iam/roles/**` | CRUD de roles |
| GET/POST/PUT/DELETE | `/iam/permissions/**` | CRUD de permisos |
| GET | `/iam/sessions/user/{userId}` | Sesiones del usuario |
| GET | `/iam/sessions/active` | Sesiones activas del sistema |
| DELETE | `/iam/sessions/{id}` | Revocar sesión |
| DELETE | `/iam/sessions/user/{userId}` | Revocar todas las sesiones del usuario |
| GET | `/iam/audit-logs` | Logs de auditoría (paginado, filtros: userId, entity, entityId) |

#### Reglas de negocio

- OTP válido por 5 minutos, máximo 3 intentos
- Contraseña almacenada como bcrypt hash
- Roles no pueden eliminarse si tienen usuarios asignados
- Todas las operaciones de estado se registran en audit log

---

### 5.2 Catalog — Catálogo de Productos

**Propósito:** Jerarquía de productos (categoría → subcategoría → producto → variante), especificaciones técnicas, imágenes, proveedores y reseñas.

#### Entidades

| Entidad | Tabla | Campos clave |
|---|---|---|
| `CaCategoryEntity` | `ca_categories` | name (único), description |
| `CaSubcategoryEntity` | `ca_subcategories` | categoryId (FK), name (único) |
| `CaBrandEntity` | `ca_brands` | name (único), websiteUrl |
| `CaSupplierEntity` | `ca_suppliers` | name (único), email, phone, address |
| `CaProductEntity` | `ca_products` | name (único), slug (único), subcategoryId, brandId, supplierId, salePrice, discountPrice, hasWarranty, warrantyMonths, isSerialized, tags (array), commission |
| `CaVariantEntity` | `ca_variants` | productId (FK), sku (único), barcode (único), name, salePrice, costPrice, weight, dimensiones |
| `CaVariantImageEntity` | `ca_variant_images` | variantId (FK), imageUrl, sortOrder |
| `CaSpecTypeEntity` | `ca_spec_types` | name (único), description |
| `CaSpecOptionEntity` | `ca_spec_options` | specTypeId (FK), name, value |
| `CaReviewEntity` | `ca_reviews` | productId (FK), userId (FK), rating (1-5), title, body |

#### Endpoints (por controlador)

- **CategoryController:** CRUD en `/catalog/categories`
- **SubcategoryController:** CRUD en `/catalog/subcategories`, filtro por categoría
- **BrandController:** CRUD en `/catalog/brands`
- **SupplierController:** CRUD en `/catalog/suppliers`
- **ProductController:** CRUD + búsqueda por subcategoría, marca, tags
- **VariantController:** CRUD + imágenes, especificaciones por variante
- **SpecTypeController / SpecOptionController:** CRUD de especificaciones
- **ReviewController:** CRUD de reseñas

#### Reglas de negocio

- `isSerialized = true` → el módulo de inventario activa el tracking de números de serie
- `hasWarranty = true` → el módulo de devoluciones crea garantías al completar órdenes
- `commission` (%) → usado por el módulo de comisiones como tasa de fallback
- Tags almacenados como array PostgreSQL para búsqueda flexible
- Los precios de variante sobreescriben el precio del producto padre

---

### 5.3 Sales — Ventas

**Propósito:** Gestión de pedidos, cotizaciones, carritos de compra, listas de deseos y cupones.

#### Entidades

| Entidad | Tabla | Campos clave |
|---|---|---|
| `SaOrderEntity` | `sa_orders` | customerId, sellerId, couponId, source, **status**, **paymentStatus**, **shipmentStatus**, withdrawalType, subtotal, discount, tax, total |
| `SaOrderItemEntity` | `sa_order_items` | orderId, variantId, warehouseId, serialNumber, quantity, purchasePrice, salePrice, discountPercentage, commission, isSerialized, **backorderQuantity** |
| `SaOrderMovementEntity` | `sa_order_movements` | orderId, fromStatus, toStatus, type, notes |
| `SaCouponEntity` | `sa_coupons` | code (único), type (PERCENTAGE/FIXED), value, minOrderAmount, maxUses, usedCount |
| `SaCouponRedemptionEntity` | `sa_coupon_redemptions` | couponId, orderId, customerId, discount |
| `SaCartEntity` | `sa_carts` | customerId, expiresAt |
| `SaCartItemEntity` | `sa_cart_items` | cartId, variantId, quantity |
| `SaQuoteEntity` | `sa_quotes` | customerId, status, total, expiresAt |
| `SaWishlistEntity` | `sa_wishlists` | customerId |
| `SaWishlistItemEntity` | `sa_wishlist_items` | wishlistId, productId |

#### Máquina de estados de la orden

```
CREATED → CONFIRMED → IN_PREPARATION → SHIPPED → COMPLETED
    ↓           ↓             ↓
CANCELLED   CANCELLED     CANCELLED
                                         ↓
                                      RETURNED
```

- `CREATED`: orden de cliente, aún sin vendedor
- `CONFIRMED`: vendedor asignado (vía `PATCH /attend`) o creada manualmente con `sellerId`
- `IN_PREPARATION`: bodega preparando
- `SHIPPED`: enviada al courier
- `COMPLETED`: entregada y confirmada → **dispara factura, comisión, asientos contables**
- `RETURNED`: devuelta → **revierte comisión**

#### Endpoints

| Método | Path | Descripción |
|---|---|---|
| GET | `/sales/orders` | Listado paginado |
| GET | `/sales/orders/customer/{customerId}` | Órdenes por cliente |
| GET | `/sales/orders/status/{status}` | Órdenes por estado |
| GET | `/sales/orders/{id}` | Detalle con ítems y movimientos |
| POST | `/sales/orders` | Crear orden |
| PATCH | `/sales/orders/{id}/attend` | Vendedor toma la orden (CREATED → CONFIRMED) |
| PATCH | `/sales/orders/{id}/status` | Cambiar estado (con `?status=` y `?notes=`) |
| PATCH | `/sales/orders/{id}/payment-status` | Actualizar estado de pago |
| PATCH | `/sales/orders/{id}/shipment-status` | Actualizar estado de envío |
| GET/POST | `/sales/coupons/**` | CRUD + validación de cupones |
| GET/POST | `/sales/carts/**` | CRUD de carritos |
| GET/POST | `/sales/quotes/**` | CRUD + conversión a orden |
| GET/POST | `/sales/wishlists/**` | CRUD de listas de deseos |

#### Reglas de negocio

**Cálculo de totales:**
```
subtotal = Σ (salePrice × quantity × (1 - discountPercentage/100))
tax      = (subtotal - discount) × tasa_combinada_IVA
total    = subtotal - discount + tax
```

**Stock:**
- Al crear: reserva `min(quantity, available)`, el resto va a `backorderQuantity`
- Al cancelar: libera stock reservado
- Al completar: confirma stock (reservedQuantity ↓)

**Crédito del cliente:**
- Si `creditLimit > 0`, valida que `total ≤ creditLimit - creditUsed`
- Al confirmar: incrementa `creditUsed`; al cancelar: lo libera

**Cupones:**
- Activo (`isActive=true`)
- No excede `maxUses`
- Subtotal ≥ `minOrderAmount`
- Un cliente solo puede usar cada cupón una vez

#### Integración con otros módulos

- **→ Inventory:** reserva/libera/confirma stock
- **→ Accounting:** lee reglas de impuesto (`AcTaxRuleRepository`)
- **→ CRM:** valida límite de crédito del cliente
- **→ IAM:** registra operaciones en audit log
- **Publica:** `OrderStatusChangedEvent` en cada cambio de estado

---

### 5.4 Inventory — Inventario

**Propósito:** Gestión de bodegas, stock por variante/bodega, movimientos, ajustes, transferencias y números de serie.

#### Entidades

| Entidad | Tabla | Campos clave |
|---|---|---|
| `InWarehouseEntity` | `in_warehouses` | name (único), address |
| `InStockEntity` | `in_stock` | variantId, warehouseId, availableQuantity, reservedQuantity, **incomingQuantity**, damagedQuantity, returnedQuantity, minStock, purchasePrice, status, version (lock optimista) |
| `InStockMovementEntity` | `in_stock_movements` | stockId, variantId, warehouseId, type, quantity, notes |
| `InSerialNumberEntity` | `in_serial_numbers` | variantId, warehouseId, serialNumber (único), status, orderItemId |
| `InAdjustmentEntity` | `in_adjustments` | variantId, warehouseId, type, reason, quantityBefore, quantityAfter |
| `InTransferEntity` | `in_transfers` | fromWarehouseId, toWarehouseId, variantId, quantity, status, approvedBy |

#### Cantidades de stock

| Campo | Descripción |
|---|---|
| `availableQuantity` | Stock disponible para venta |
| `reservedQuantity` | Asignado a órdenes confirmadas, no despachado |
| `incomingQuantity` | En camino desde proveedores (se decrementa al recibir GoodsReceipt) |
| `damagedQuantity` | Dañado/desechado |
| `returnedQuantity` | Devuelto por clientes, en proceso de refabricación |

#### Tipos de movimiento

| Tipo | Efecto |
|---|---|
| `RESERVED` | available ↓, reserved ↑ (creación de orden) |
| `RELEASE` | reserved ↓, available ↑ (cancelación) |
| `SOLD` | reserved ↓ (completar orden) |
| `PURCHASE_RECEIPT` | available ↑, incoming ↓ |
| `SUPPLIER_RETURN` | available ↓ (devolución a proveedor) |
| `RETURN_RESTOCK` | available ↑ (reingreso de devolución) |
| `SCRAP` | damaged ↑ |
| `REFURBISH` | returned ↑ |
| `ADJUSTMENT` | corrección manual |

#### Endpoints principales

| Método | Path | Descripción |
|---|---|---|
| GET | `/inventory/stock/warehouse/{id}` | Stock en bodega |
| GET | `/inventory/stock/variant/{id}` | Stock de variante |
| GET | `/inventory/stock/alerts` | Ítems bajo stock mínimo |
| PATCH | `/inventory/stock/variant/{vId}/warehouse/{wId}/min-stock` | Actualizar stock mínimo |
| POST | `/inventory/stock/adjust` | Ajuste manual |
| GET | `/inventory/warehouses/**` | CRUD de bodegas |
| GET/POST/PATCH | `/inventory/serial-numbers/**` | Gestión de números de serie |
| GET/POST/PATCH | `/inventory/transfers/**` | Transferencias entre bodegas |

#### Serie de números de serie

```
IN_STOCK → (assign) → SOLD → (returned) → RETURNED
```

- Registro único: `(variantId, serialNumber)`
- `assign(id, orderItemId)`: solo si status = `IN_STOCK`
- `returned(id)`: cambia a `RETURNED`

#### Transferencias entre bodegas

```
PENDING → APPROVED (ejecuta movimiento de balances) → COMPLETED
       → REJECTED
```

---

### 5.5 CRM — Clientes

**Propósito:** Perfiles de clientes, leads, tickets de soporte, notas y direcciones.

#### Entidades

| Entidad | Tabla | Campos clave |
|---|---|---|
| `CrCustomerEntity` | `cr_customers` | userId (FK, opcional), firstName, lastName, email (único), phone (único), documentType, documentNumber (único), segment, creditLimit, creditUsed, totalOrders, totalSpent, lastOrderAt |
| `CrAddressEntity` | `cr_addresses` | customerId (FK), type (BILLING/SHIPPING), street, city, state, country, isDefault |
| `CrLeadEntity` | `cr_leads` | firstName, lastName, email (único), source, status (NEW→CONTACTED→QUALIFIED→CONVERTED/LOST) |
| `CrTicketEntity` | `cr_tickets` | customerId, orderId, subject, description, status, priority (LOW/MEDIUM/HIGH), assignedTo |
| `CrCustomerNoteEntity` | `cr_customer_notes` | customerId, author (userId), content, type |

#### Segmentos de cliente

Valores comunes: `RETAIL`, `WHOLESALE`, `VIP`, `CORPORATE`

#### Tipos de documento (Colombia)

`CC` (Cédula), `NIT`, `CE` (Cédula Extranjería), `PASAPORTE`

#### Endpoints principales

- `GET/POST/PUT/DELETE /crm/customers/**` — CRUD de clientes
- `GET /crm/customers/segment/{segment}` — Clientes por segmento
- `GET/POST /crm/leads/**` — CRUD de leads
- `GET/POST/PATCH /crm/tickets/**` — Gestión de tickets con estados
- `GET/POST /crm/addresses/**` — Direcciones
- `GET/POST /crm/customer-notes/**` — Notas de cliente

#### Reglas de negocio

- Límite de crédito (`creditLimit`) validado por el módulo de ventas al crear órdenes
- `creditUsed` se incrementa al confirmar y libera al cancelar
- Conversión lead → cliente actualiza status a `CONVERTED` y crea `CrCustomerEntity`

---

### 5.6 Payment — Pagos

**Propósito:** Transacciones de pago, reembolsos, métodos de pago guardados e integración con pasarelas via webhooks.

#### Entidades

| Entidad | Tabla | Campos clave |
|---|---|---|
| `PaTransactionEntity` | `pa_transactions` | orderId, customerId, amount, method (CREDIT_CARD/DEBIT_CARD/BANK_TRANSFER/WALLET), status (PENDING→COMPLETED/FAILED/CANCELLED), transactionNumber, channel |
| `PaRefundEntity` | `pa_refunds` | transactionId, orderId, amount, reason, status (PENDING→APPROVED/REJECTED→COMPLETED) |
| `PaPaymentMethodEntity` | `pa_payment_methods` | customerId, type, lastFourDigits, expiryMonth, expiryYear, isDefault |
| `PaWebhookEntity` | `pa_webhooks` | provider, eventType, payload (JSON), status (RECEIVED→PROCESSED/FAILED), processedAt |

#### Endpoints

| Método | Path | Descripción |
|---|---|---|
| GET | `/payment/transactions/order/{orderId}` | Transacciones de la orden |
| GET | `/payment/transactions/{id}` | Detalle |
| POST | `/payment/transactions` | Crear transacción |
| PATCH | `/payment/transactions/{id}/status` | Actualizar estado |
| GET | `/payment/refunds` | Listado paginado |
| POST | `/payment/refunds` | Crear reembolso |
| PATCH | `/payment/refunds/{id}/status` | Aprobar/rechazar reembolso |
| POST | `/payment/webhooks/{provider}` | Recibir webhook de pasarela (público) |

#### Webhooks procesados

| Evento | Acción |
|---|---|
| `payment.completed` | Marca transacción como COMPLETED, actualiza `paymentStatus` de la orden, publica `PaymentCompletedEvent`, crea `BankTransaction` (si `DEFAULT_BANK_ACCOUNT_ID` configurado) |
| `payment.failed` | Marca transacción como FAILED |
| `payment.refunded` | Actualiza `paymentStatus` de la orden a REFUNDED |

#### Eventos publicados

- `PaymentCompletedEvent` → dispara actualización de factura + asiento contable
- `RefundApprovedEvent` → dispara asiento contable de reembolso

---

### 5.7 Billing — Facturación

**Propósito:** Facturas electrónicas, notas crédito, resoluciones de numeración DIAN y respuestas de la DIAN.

#### Entidades

| Entidad | Tabla | Campos clave |
|---|---|---|
| `BiInvoiceEntity` | `bi_invoices` | orderId (FK, único), resolutionId, invoiceNumber (único), cufe, status (DRAFT→ISSUED/ACCEPTED/REJECTED→PAID/CANCELLED), subtotal, tax, total, paidAmount, balanceDue, issuedAt |
| `BiInvoiceItemEntity` | `bi_invoice_items` | invoiceId, description, quantity, unitPrice, taxRate, subtotal, taxAmount, total |
| `BiCreditNoteEntity` | `bi_credit_notes` | invoiceId, noteNumber (único), reason, amount, status (DRAFT→SENT→ACCEPTED/REJECTED), cufe, issuedAt |
| `BiResolutionEntity` | `bi_resolutions` | prefix, fromNumber, toNumber, currentNumber, isActive |
| `BiDianResponseEntity` | `bi_dian_responses` | referenceId, referenceType, statusCode, message, rawResponse |

#### Endpoints

| Método | Path | Descripción |
|---|---|---|
| GET | `/billing/invoices/order/{orderId}` | Factura de la orden |
| GET | `/billing/invoices/status/{status}` | Por estado (paginado) |
| GET | `/billing/invoices/{id}` | Detalle con ítems |
| POST | `/billing/invoices` | Crear factura |
| PATCH | `/billing/invoices/{id}/status` | Cambiar estado |
| PATCH | `/billing/invoices/{id}/payment` | Registrar pago parcial (`?amount=`) |
| GET | `/billing/invoices` (repository) | `findUnpaidInvoices()` — todas las no pagadas |
| GET/POST/PATCH | `/billing/credit-notes/**` | CRUD de notas crédito |
| GET/POST | `/billing/resolutions/**` | Gestión de resoluciones DIAN |
| GET/POST | `/billing/dian/**` | Respuestas DIAN |

#### Flujo automático

1. Orden → `COMPLETED` → `BillingEventListener` crea factura automáticamente
2. `PaymentCompletedEvent` → `BillingEventListener` llama `applyPayment()` → actualiza `paidAmount` y `balanceDue`; si `balanceDue = 0` → status = `PAID`

#### Respuestas DIAN

- `statusCode = 200` o `ACCEPTED` → factura pasa a `ACCEPTED`, se guarda el `cufe`
- Cualquier otro código → factura pasa a `REJECTED`

---

### 5.8 Accounting — Contabilidad

**Propósito:** Plan de cuentas (PUC colombiano), diario de asientos de doble entrada, períodos fiscales, reglas de impuesto, gastos y centro de costos.

#### Entidades

| Entidad | Tabla | Campos clave |
|---|---|---|
| `AcAccountEntity` | `ac_accounts` | code (único, ej. "1305"), name (único), type (ASSET/LIABILITY/EQUITY/INCOME/EXPENSE), parentId (jerarquía), isPostable |
| `AcJournalEntity` | `ac_journals` | type (SALE/PAYMENT/REFUND/EXPENSE/ADJUSTMENT), description, referenceId, referenceType, fiscalPeriodId, status (POSTED/REVERSED), isReversed, reversedById |
| `AcJournalItemEntity` | `ac_journal_items` | journalId, accountId, debitAmount, creditAmount, description |
| `AcFiscalPeriodEntity` | `ac_fiscal_periods` | name (ej. "2024-01"), startDate, endDate, status (OPEN/CLOSED) |
| `AcTaxRuleEntity` | `ac_tax_rules` | type (SALE/PURCHASE), rate (%), isActive |
| `AcExpenseEntity` | `ac_expenses` | category, description, amount, date, status, costCenterId |
| `AcCostCenterEntity` | `ac_cost_centers` | code, name |

#### Plan de Cuentas (PUC colombiano estándar)

| Código | Cuenta | Uso en el sistema |
|---|---|---|
| `1105` | Caja general | Débito en pago recibido; Crédito en reembolso |
| `1305` | Clientes (CxC) | Débito al completar orden; Crédito al recibir pago |
| `2408` | IVA por pagar | Crédito al completar venta con impuesto |
| `4135` | Comercio al por menor | Crédito en ingresos por venta |

#### Asientos automáticos

**Al completar una orden (`OrderStatusChangedEvent`):**
```
DR 1305 (CxC)        total de la orden
  CR 4135 (Ventas)   subtotal neto
  CR 2408 (IVA)      valor del impuesto
```

**Al completar un pago (`PaymentCompletedEvent`):**
```
DR 1105 (Caja)       monto del pago
  CR 1305 (CxC)      misma cantidad
```

**Al aprobar un reembolso (`RefundApprovedEvent`):**
```
DR 1305 (CxC)        monto del reembolso
  CR 1105 (Caja)     misma cantidad
```

> Si las cuentas con esos códigos no existen, el asiento se omite con `log.warn` (no falla el flujo).

#### Endpoints

| Método | Path | Descripción |
|---|---|---|
| GET | `/accounting/journals/fiscal-period/{id}` | Asientos del período |
| GET | `/accounting/journals/reference/{refId}` | Asientos por referencia |
| GET | `/accounting/journals/{id}` | Detalle |
| POST | `/accounting/journals` | Crear asiento |
| POST | `/accounting/journals/{id}/reverse` | Revertir asiento |
| GET | `/accounting/trial-balance` | Balance de comprobación (`?fiscalPeriodId=`) |
| CRUD | `/accounting/accounts/**` | Plan de cuentas |
| CRUD | `/accounting/fiscal-periods/**` | Períodos fiscales |
| CRUD | `/accounting/tax-rules/**` | Reglas de impuesto |
| CRUD | `/accounting/expenses/**` | Gastos |
| CRUD | `/accounting/cost-centers/**` | Centros de costo |

#### Reglas de negocio

- No se pueden crear asientos en períodos `CLOSED`
- Los asientos `POSTED` son inmutables — solo se puede revertir (crea asiento espejo)
- La reversión: intercambia débito/crédito, tipo = `REVERSAL`, marca original con `isReversed = true`

---

### 5.9 Procurement — Compras

**Propósito:** Órdenes de compra a proveedores, recepción de mercancía, facturas de proveedor y devoluciones a proveedor.

#### Entidades

| Entidad | Tabla | Campos clave |
|---|---|---|
| `PuPurchaseOrderEntity` | `pu_purchase_orders` | supplierId (FK), externalInvoice, status (PENDING→PARTIAL/RECEIVED/CANCELLED), subtotal, discount, tax, total, expectedAt |
| `PuPurchaseItemEntity` | `pu_purchase_items` | purchaseOrderId, variantId, quantity, receivedQuantity, unitPrice, unitDiscount, isSerialized |
| `PuGoodsReceiptEntity` | `pu_goods_receipts` | purchaseOrderId, warehouseId, notes, receivedAt |
| `PuGoodsReceiptItemEntity` | `pu_goods_receipt_items` | goodsReceiptId, purchaseItemId, receivedQuantity, serialNumbers |
| `PuSupplierInvoiceEntity` | `pu_supplier_invoices` | purchaseOrderId, invoiceNumber (único), amount, dueDate, status (PENDING→APPROVED→PAID) |
| `PuSupplierReturnEntity` | `pu_supplier_returns` | purchaseOrderId, supplierId, warehouseId, status, reason |
| `PuSupplierReturnItemEntity` | `pu_supplier_return_items` | supplierReturnId, variantId, quantity, unitPrice |

#### Flujo de recepción de mercancía

1. Crear `PuGoodsReceiptEntity` con los ítems recibidos
2. Actualiza `receivedQuantity` en cada `PuPurchaseItemEntity`
3. Valida que `receivedQuantity ≤ quantity` pendiente
4. Llama `StockService.adjustAvailable()` → `PURCHASE_RECEIPT` (stock disponible ↑)
5. Llama `StockService.adjustIncoming()` con `-qty` (incomingQuantity ↓)
6. Actualiza status de la PO: `RECEIVED` (todo) o `PARTIAL` (algo)
7. **Crea automáticamente** `SupplierInvoice` con el valor recibido

#### Endpoints principales

| Método | Path | Descripción |
|---|---|---|
| GET | `/procurement/purchase-orders/supplier/{id}` | POs del proveedor (paginado) |
| GET | `/procurement/purchase-orders/status/{status}` | Por estado (paginado) |
| GET | `/procurement/purchase-orders/{id}` | Detalle con ítems |
| POST | `/procurement/purchase-orders` | Crear PO |
| PATCH | `/procurement/purchase-orders/{id}/status` | Cambiar estado |
| GET/POST/GET | `/procurement/goods-receipts/**` | Recepción de mercancía |
| GET/POST/PATCH | `/procurement/supplier-invoices/**` | Facturas de proveedor |
| GET/POST/PATCH | `/procurement/supplier-returns/**` | Devoluciones a proveedor |

---

### 5.10 Logistics — Logística

**Propósito:** Órdenes de fulfillment (picking/packing), envíos por courier, tracking de entrega y webhooks de estado.

#### Entidades

| Entidad | Tabla | Campos clave |
|---|---|---|
| `LoFulfillmentOrderEntity` | `lo_fulfillment_orders` | orderId, warehouseId, status (PENDING→PICKING→READY→SHIPPED/CANCELLED), assignedTo, startedAt, completedAt |
| `LoFulfillmentItemEntity` | `lo_fulfillment_items` | fulfillmentOrderId, orderItemId, quantityRequested, quantityPicked, status |
| `LoCourierEntity` | `lo_couriers` | name, code, apiKey, webhookUrl, isActive |
| `LoShipmentEntity` | `lo_shipments` | orderId, courierId, trackingNumber, status (PENDING→SHIPPED→IN_TRANSIT→DELIVERED/FAILED), address, city, estimatedAt, deliveredAt |
| `LoShipmentTrackingEntity` | `lo_shipment_tracking` | shipmentId, status, description, location, createdAt |

#### Flujo automático: Orden confirmada → Fulfillment

1. `OrderStatusChangedEvent` (toStatus = `CONFIRMED`) → `LogisticsEventListener`
2. Agrupa ítems de la orden por `warehouseId`
3. Crea un `FulfillmentOrder` por bodega (excluyendo cantidades en backorder)

#### Flujo de despacho

1. Fulfillment → `PICKING`: bodeguero registra cantidades picadas por ítem
2. Fulfillment → `READY`: todo picado
3. Fulfillment → `SHIPPED`: **actualiza automáticamente** `shipmentStatus` de la orden a `SHIPPED`

#### Webhooks de courier

`POST /logistics/shipments/webhook` (ruta pública):
- Recibe `trackingNumber + status + description + location`
- Busca el envío por `trackingNumber`
- Agrega evento de tracking
- Actualiza status del envío → si llega a `DELIVERED`, propaga a la orden

#### Endpoints principales

- `/logistics/fulfillments/**` — CRUD + actualizar estado e ítems
- `/logistics/shipments/**` — CRUD + tracking + webhook
- `/logistics/couriers/**` — CRUD de couriers

---

### 5.11 Commission — Comisiones

**Propósito:** Calcular y pagar comisiones a vendedores basadas en ventas y reglas configurables.

#### Entidades

| Entidad | Tabla | Campos clave |
|---|---|---|
| `CoCommissionEntity` | `co_commissions` | sellerId, fiscalPeriodId, grossAmount, deductions, totalPayment, status (PENDING→APPROVED→PAID/REVERSED), isReversed, reversedById |
| `CoCommissionItemEntity` | `co_commission_items` | commissionId, orderItemId, amount, isDeduction |
| `CoCommissionRuleEntity` | `co_commission_rules` | sellerId (opcional), variantId (opcional), categoryId (opcional), rate (%), priority, isActive |

#### Cálculo automático de comisión

Disparado por `OrderStatusChangedEvent` (toStatus = `COMPLETED`) en `CommissionEventListener`:

1. Obtiene la orden y sus ítems
2. Por cada ítem, busca la regla más específica con `findBestRule(sellerId, variantId)`:
   - Prioridad 1: seller + variant específico
   - Prioridad 2: seller específico
   - Prioridad 3: variant específico
   - Prioridad 4: regla global
   - Fallback: campo `commission` del ítem de la orden
3. Calcula: `amount = salePrice × quantity × rate / 100`
4. Crea `CoCommissionEntity` en el período fiscal activo

#### Reversión de comisión

- `POST /commissions/{id}/reverse` — manual
- **Automática** al retornar una orden: `ReturnCommissionListener` escucha `OrderStatusChangedEvent` (toStatus = `RETURNED`) y revierte la comisión más reciente del vendedor en el período actual

#### Endpoints

| Método | Path | Descripción |
|---|---|---|
| GET | `/commissions/seller/{sellerId}` | Por vendedor |
| GET | `/commissions/fiscal-period/{id}` | Por período |
| GET | `/commissions/status/{status}` | Por estado |
| POST | `/commissions` | Crear manual |
| PATCH | `/commissions/{id}/status` | Aprobar/pagar |
| POST | `/commissions/{id}/reverse` | Revertir |
| GET (repo) | Query `sumBySellerAndPeriod` | Total comisiones para nómina |

---

### 5.12 Returns — Devoluciones

**Propósito:** Gestión de devoluciones de clientes, garantías y reclamos de garantía.

#### Entidades

| Entidad | Tabla | Campos clave |
|---|---|---|
| `ReReturnEntity` | `re_returns` | orderId, type (RETURN/WARRANTY), status (PENDING→COMPLETED/REJECTED), notes |
| `ReReturnItemEntity` | `re_return_items` | returnId, orderItemId, replacementOrderItemId, quantity, refundType, status, detail, disposition |
| `ReWarrantyEntity` | `re_warranties` | orderId, variantId, expiresAt, status (ACTIVE/CLAIMED/EXPIRED) |
| `ReWarrantyClaimEntity` | `re_warranty_claims` | warrantyId, description, status, resolution |

#### Disposición de ítems devueltos

| Disposition | Efecto en inventario |
|---|---|
| `RESTOCK` | `StockService.adjustAvailable()` → `RETURN_RESTOCK` (available ↑) |
| `SCRAP` | `StockService.incrementDamaged()` → damaged ↑ |
| `REFURBISH` | `StockService.incrementReturned()` → returned ↑ |

#### Ventana de devolución

- Configurada en `sy_settings` con key `RETURN_WINDOW_DAYS`
- `ReturnService.create()` valida que `order.createdAt + windowDays > now()`
- Si la configuración no existe, se permite la devolución (graceful degradation)

#### Reembolso automático al completar devolución

Cuando `updateStatus()` → `COMPLETED` y `type = RETURN`:
1. Busca la transacción de pago más reciente de la orden
2. Calcula el total devuelto: `Σ (orderItem.salePrice × returnItem.quantity)`
3. Llama `RefundService.create()` con `min(calculado, tx.amount)`

#### Endpoints

| Método | Path |
|---|---|
| GET | `/returns/order/{orderId}` |
| GET | `/returns/status/{status}` |
| GET | `/returns/{id}` |
| POST | `/returns` |
| PATCH | `/returns/{id}/status` |
| PATCH | `/returns/{returnId}/items/{itemId}/status` |
| CRUD | `/returns/warranties/**` |

---

### 5.13 Notification — Notificaciones

**Propósito:** Envío de notificaciones (email, SMS, push) y gestión de plantillas.

#### Entidades

| Entidad | Tabla | Campos clave |
|---|---|---|
| `NoNotificationEntity` | `no_notifications` | recipient, channel (EMAIL/SMS/PUSH), type, status (PENDING→SENT/FAILED), content, sentAt |
| `NoTemplateEntity` | `no_templates` | name (único), subject, body, channel, type, isActive |

#### Endpoints

| Método | Path | Descripción |
|---|---|---|
| GET | `/notifications/notifications` | Listado paginado |
| POST | `/notifications/notifications` | Enviar notificación |
| GET | `/notifications/templates` | Plantillas activas |
| GET | `/notifications/templates/type/{type}` | Por tipo |
| GET | `/notifications/templates/{id}` | Detalle |
| POST | `/notifications/templates` | Crear plantilla |
| PUT | `/notifications/templates/{id}` | Actualizar plantilla |
| DELETE | `/notifications/templates/{id}` | Desactivar plantilla |
| GET | `/notifications/stream/**` | SSE stream (público) |

#### Eventos escuchados

`DomainEventListener` actúa sobre:
- `OrderStatusChangedEvent` → email/push al cliente con nuevo estado
- `PaymentCompletedEvent` → confirmación de pago

---

### 5.14 System — Sistema

**Propósito:** Configuración global de la aplicación y feature flags.

#### Entidades

| Entidad | Tabla | Campos clave |
|---|---|---|
| `SySettingEntity` | `sy_settings` | key (único), value (TEXT), description, isPublic |

#### Keys de configuración importantes

| Key | Ejemplo | Módulo que lo usa |
|---|---|---|
| `RETURN_WINDOW_DAYS` | `30` | Returns |
| `DEFAULT_BANK_ACCOUNT_ID` | `<UUID>` | Payment (webhook → BankTransaction) |
| `CASH_ACCOUNT_ID` | `<UUID>` | Treasury (cierre de caja → journal) |
| `CASH_CLEARING_ACCOUNT_ID` | `<UUID>` | Treasury |

#### Endpoints

| Método | Path |
|---|---|
| GET | `/system/settings/public` (público) |
| GET | `/system/settings` |
| PUT | `/system/settings` (upsert) |

---

### 5.15 Treasury — Tesorería

**Propósito:** Cuentas bancarias, cajas registradoras, movimientos de caja, cierres diarios y transferencias entre cuentas.

#### Entidades

| Entidad | Tabla | Campos clave |
|---|---|---|
| `TeBankAccountEntity` | `te_bank_accounts` | accountNumber, bankCode, accountName, balance, currency, isActive |
| `TeBankTransactionEntity` | `te_bank_transactions` | bankAccountId, type (CREDIT/DEBIT), amount, description, referenceId, referenceType, reconciled, reconciledAt, transactionDate |
| `TeCashRegisterEntity` | `te_cash_registers` | name, openingBalance, totalIn, totalOut, status (OPEN/CLOSED), openedAt, closedAt |
| `TeCashMovementEntity` | `te_cash_movements` | registerId, type (IN/OUT), amount, description, reference, paymentMethod |
| `TeCashClosingEntity` | `te_cash_closings` | registerId, net, systemTotal, physicalCount, difference, notes |
| `TeTreasuryTransferEntity` | `te_treasury_transfers` | fromType, fromId, toType, toId, amount, description, status (PENDING→COMPLETED/REJECTED), approvedBy, approvedAt |

#### Flujo de cierre de caja

Al `close()` en `CashRegisterService`:
1. Crea `TeCashClosingEntity` con la conciliación
2. Si `net ≠ 0`, crea asiento contable usando `CASH_ACCOUNT_ID` y `CASH_CLEARING_ACCOUNT_ID` de settings

#### Transferencias con aprobación

```
transfer() → PENDING (sin mover balances)
           → approve() → ejecuta movimiento → COMPLETED
           → reject() → REJECTED
```

Soporta: banco→banco, caja→caja, banco→caja, caja→banco

#### BankTransaction automática

Cuando el webhook de pago se procesa, si `DEFAULT_BANK_ACCOUNT_ID` está en settings, crea automáticamente un `TeBankTransactionEntity` tipo `CREDIT`.

#### Endpoints

- `/treasury/bank-accounts/**` — CRUD
- `/treasury/bank-transactions/**` — registro, reconciliación
- `/treasury/cash-registers/**` — apertura y cierre
- `/treasury/cash-movements/**` — movimientos
- `/treasury/transfers/**` — transferencias con flujo de aprobación

---

### 5.16 Reporting — Reportes

**Propósito:** KPIs, snapshots de estado y análisis de tendencias temporales.

#### Entidades

| Entidad | Tabla | Campos clave |
|---|---|---|
| `RpSnapshotEntity` | `rp_snapshots` | type, periodFrom, periodTo, data (JSON), createdAt |
| `RpKpiMetricEntity` | `rp_kpi_metrics` | name, value, unit, periodFrom, periodTo, createdAt |

#### KPIs calculados automáticamente (job diario)

`KpiJob` ejecuta `@Scheduled(cron = "#{@jobProperties.kpiDailyCron}")` con los datos del día anterior:

| KPI | Fuente |
|---|---|
| `daily_sales` | `SaOrderRepository.sumDailySales()` |
| `daily_orders` | `SaOrderRepository.countDailyOrders()` |
| `daily_margin` | `SaOrderRepository.sumDailyMargin()` |
| `daily_cancellations` | `SaOrderRepository.countDailyCancellations()` |

#### Endpoint de tendencias

`GET /reporting/kpi/{name}/trend?currentFrom=&currentTo=&previousFrom=&previousTo=`

Retorna `KpiTrendDto`:
```json
{
  "name": "daily_sales",
  "currentValue": 5000000,
  "previousValue": 4200000,
  "changeAbsolute": 800000,
  "changePercent": 19.05
}
```

#### Todos los endpoints

| Método | Path |
|---|---|
| GET | `/reporting/snapshots/{type}` |
| GET | `/reporting/snapshots/{type}/period?from=&to=` |
| GET | `/reporting/snapshots/detail/{id}` |
| POST | `/reporting/snapshots` |
| GET | `/reporting/kpi?from=&to=` |
| GET | `/reporting/kpi/{name}` |
| POST | `/reporting/kpi` |
| GET | `/reporting/kpi/{name}/trend?currentFrom=&currentTo=&previousFrom=&previousTo=` |

---

## 6. Flujos de Negocio End-to-End

### Flujo completo de venta

```
1. Cliente crea orden (POST /sales/orders)
   → Stock reservado (inventario)
   → Crédito validado (CRM)
   → Impuesto calculado (accounting)

2. Vendedor atiende (PATCH /sales/orders/{id}/attend)
   → Status: CREATED → CONFIRMED
   → [EVENTO] OrderStatusChangedEvent(CONFIRMED)
     → Logistics: crea FulfillmentOrders por bodega

3. Bodega pica y despacha (PATCH /fulfillments/{id}/status → SHIPPED)
   → Order.shipmentStatus → SHIPPED

4. Courier entrega (webhook POST /logistics/shipments/webhook)
   → Shipment.status → DELIVERED
   → Order.shipmentStatus → DELIVERED

5. Se marca como completada (PATCH /sales/orders/{id}/status → COMPLETED)
   → Stock confirmado (reservedQty ↓)
   → [EVENTO] OrderStatusChangedEvent(COMPLETED)
     → Billing: crea factura
     → Accounting: DR:CxC / CR:Ventas + IVA
     → Commission: calcula comisión del vendedor

6. Pago recibido (webhook POST /payment/webhooks/{provider})
   → Transaction.status → COMPLETED
   → Order.paymentStatus → PAID
   → [EVENTO] PaymentCompletedEvent
     → Billing: factura.paidAmount actualizado, status → PAID
     → Accounting: DR:Caja / CR:CxC
     → Treasury: crea BankTransaction
```

### Flujo de devolución

```
1. Cliente solicita devolución (POST /returns)
   → Valida ventana de devolución (RETURN_WINDOW_DAYS)

2. Se aprueba la devolución (PATCH /returns/{id}/status → COMPLETED)
   → Stock ajustado según disposición (RESTOCK/SCRAP/REFURBISH)
   → [AUTO] RefundService.create() → reembolso al cliente
   → [EVENTO] OrderStatusChangedEvent(RETURNED)
     → Commission: revierte comisión del vendedor

3. Se aprueba el reembolso (PATCH /payment/refunds/{id}/status → APPROVED)
   → [EVENTO] RefundApprovedEvent
     → Accounting: DR:CxC / CR:Caja
```

### Flujo de compra a proveedor

```
1. Crear PO (POST /procurement/purchase-orders)

2. Recibir mercancía (POST /procurement/goods-receipts)
   → Stock.availableQuantity ↑
   → Stock.incomingQuantity ↓
   → PO.status → PARTIAL / RECEIVED
   → [AUTO] Crea SupplierInvoice

3. Aprobar y pagar factura proveedor
   (PATCH /procurement/supplier-invoices/{id}/status → PAID)
```

---

## 7. Base de Datos

### Conexión

```bash
# Via WSL (desarrollo local)
wsl -d Ubuntu-22.04 -e docker exec -it postgresdb psql -U postgres -d codexly_db
```

**Parámetros:**
- Base de datos: `codexly_db`
- Schema: `codexly`
- Usuario: `postgres`
- Puerto: `5432`

### Reglas de DDL

- **NUNCA** usar `ddl-auto: create` o `update` — siempre `validate`
- Todos los cambios de esquema via `ALTER TABLE` / `CREATE TABLE` directo en PostgreSQL
- La aplicación valida el esquema al arrancar pero no lo modifica

### Tipos de datos

| Tipo Java | Tipo PostgreSQL |
|---|---|
| UUID | `UUID` |
| OffsetDateTime | `TIMESTAMP WITH TIME ZONE` |
| BigDecimal (financial) | `NUMERIC(19,2)` |
| String (corta) | `VARCHAR(n)` |
| String (larga) | `TEXT` |
| Boolean | `BOOLEAN` |
| Long (stock) | `BIGINT` |

### HikariCP

- Max conexiones: 10
- Min idle: 5

---

## 8. Configuración y Despliegue

### Comandos

```bash
# Ejecutar
./mvnw spring-boot:run

# Compilar
./mvnw clean package

# Tests
./mvnw test
```

### Variables de entorno / `application.yaml`

```yaml
codexly:
  authentication:
    jwt:
      internalSecret: <secret>
      internalExpiration: 28800
      externalSecret: <secret>
      externalExpiration: 3600
      externalRefreshExpiration: 604800
  security:
    publicPaths:
      - { path: "/iam/sign-in", method: POST }
      # ...
  jobs:
    kpiDailyCron: "0 5 0 * * *"   # 00:05 AM diario

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/codexly_db
    username: postgres
    password: <password>
  jpa:
    hibernate:
      ddl-auto: validate
    properties:
      hibernate.default_schema: codexly
```

### Settings requeridos en BD

Para que los flujos automáticos funcionen, insertar en `codexly.sy_settings`:

```sql
INSERT INTO codexly.sy_settings (key, value, description, is_public) VALUES
  ('RETURN_WINDOW_DAYS',       '30',    'Días máximos para aceptar devoluciones', false),
  ('DEFAULT_BANK_ACCOUNT_ID',  '<uuid>','ID de cuenta bancaria por defecto para pagos', false),
  ('CASH_ACCOUNT_ID',          '<uuid>','Cuenta 1105 Caja para asientos de cierre', false),
  ('CASH_CLEARING_ACCOUNT_ID', '<uuid>','Cuenta clearing para cierre de caja', false);
```

### Cuentas contables requeridas

Para los asientos automáticos, deben existir cuentas con estos códigos:

```sql
INSERT INTO codexly.ac_accounts (code, name, type, is_postable) VALUES
  ('1105', 'Caja general',          'ASSET',     true),
  ('1305', 'Clientes',              'ASSET',     true),
  ('2408', 'IVA por pagar',         'LIABILITY', true),
  ('4135', 'Comercio al por menor', 'INCOME',    true);
```

---

*Generado automáticamente desde el código fuente de Codexly.*
