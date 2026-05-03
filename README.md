# Prueba Técnica Android - Redeban

Aplicación Android nativa desarrollada con **Jetpack Compose** que simula el flujo transaccional de un datáfono. Permite autorizar pagos, visualizar el resultado de la transacción, consultar el historial local y anular transacciones previamente aprobadas.

## Descripción general

El proyecto implementa un flujo de pagos orientado a medios transaccionales. La aplicación permite ingresar un monto, consumir una API de pruebas para autorizar la transacción, procesar la información financiera recibida en formato hexadecimal, almacenar el resultado localmente y mostrar el historial de operaciones de forma reactiva.

La solución fue construida siguiendo principios de **Clean Architecture**, patrón **MVVM**, persistencia local con **Room**, comunicación HTTP con **Retrofit + OkHttp**, e inyección de dependencias con **Hilt**.

## Funcionalidades implementadas

- Ingreso de monto mediante interfaz tipo datáfono.
- Autorización de pagos contra API remota.
- Manejo visual de transacciones aprobadas y rechazadas.
- Procesamiento de `hexData` en capa de datos.
- Enmascaramiento del número de tarjeta, mostrando solo los primeros 6 y últimos 4 dígitos.
- Persistencia local del historial de transacciones con Room.
- Observación reactiva del historial mediante `Flow`.
- Anulación de transacciones previamente aprobadas desde el historial.
- Actualización automática del estado de una transacción anulada en la UI.
- Manejo de estados `Loading`, `Success`, `Rejected` y `NetworkError`.
- Pruebas unitarias para lógica de parsing, enmascaramiento y casos de uso.
- Prueba de UI con Jetpack Compose.

## API de pruebas

La aplicación consume la siguiente base URL:

```text
https://test-android-redeban.proxy.beeceptor.com/
```

Endpoints utilizados:

```text
POST /api/payments/authorization
POST /api/payments/annulment
```

Todas las peticiones incluyen de forma global el header obligatorio:

```text
Authorization: Basic MDAwMTIzMDAwQUJD
```

Este header se inyecta mediante un interceptor de OkHttp configurado en `NetworkModule`, evitando agregarlo manualmente en cada llamada.

## Comportamiento transaccional

### Autorización aprobada

Para cualquier monto diferente a `99999`, la API responde una transacción aprobada:

```json
{
  "receiptId": "8f72-4b0b-886b",
  "statusCode": "00",
  "statusDescription": "Aprobada",
  "hexData": "313233343536373839303132333435364431323132323031"
}
```

La aplicación interpreta `statusCode == "00"` como operación aprobada.

### Autorización rechazada

Cuando el monto enviado es `99999`, la API responde una transacción rechazada:

```json
{
  "receiptId": "null",
  "statusCode": "51",
  "statusDescription": "Fondos Insuficientes",
  "hexData": ""
}
```

La aplicación interpreta cualquier `statusCode` diferente de `"00"` como operación rechazada.

### Anulación

La anulación se realiza utilizando el `receiptId` de una transacción aprobada:

```json
{
  "receiptId": "8f72-4b0b-886b"
}
```

Respuesta esperada:

```json
{
  "statusCode": "00",
  "statusDescription": "Anulada"
}
```

Cuando la anulación es exitosa, el estado local de la transacción se actualiza a `ANULADA` y el historial se refresca automáticamente por medio de Room + Flow.

## Nota técnica sobre Beeceptor

Durante la integración se detectó que el mock de Beeceptor seleccionaba reglas diferentes dependiendo de la coincidencia textual exacta del body JSON. Por esta razón, el request de autorización se envía con un formato JSON compatible con la regla del mock.

Esta adaptación no cambia la lógica transaccional de la aplicación: la UI y el repositorio siguen tomando la decisión exclusivamente con base en el `statusCode` retornado por la API.

## Procesamiento de `hexData`

La respuesta aprobada incluye un campo `hexData` que representa una trama financiera en hexadecimal.

Ejemplo:

```text
313233343536373839303132333435364431323132323031
```

El procesamiento se realiza en la capa de datos:

1. Se convierte el string hexadecimal a ASCII.
2. Se extrae el número de tarjeta antes del separador `D`.
3. Se enmascara la tarjeta dejando visibles solo los primeros 6 y últimos 4 dígitos.

Ejemplo de resultado:

```text
123456******3456
```

La capa de presentación no conoce ni procesa el JSON crudo ni el valor original de `hexData`.

## Arquitectura

El proyecto está organizado bajo Clean Architecture:

```text
app/src/main/java/com/portosdev/pruebaredeban/
├── config/
├── core/
├── data/
│   ├── local/
│   ├── mapper/
│   ├── parser/
│   ├── remote/
│   └── repository/
├── di/
├── domain/
│   ├── model/
│   ├── repository/
│   └── usecases/
└── presentation/
    ├── components/
    ├── navigation/
    ├── screen/
    ├── state/
    ├── ui/
    └── viewmodel/
```

### Capa `data`

Responsable de la comunicación con la API, persistencia local, procesamiento de `hexData`, mapeo de entidades y resolución de datos.

Componentes principales:

- `PaymentApiService`
- `PaymentRepositoryImpl`
- `RedebanDatabase`
- `TransactionDao`
- `TransactionEntity`
- `HexFinancialDataParser`
- `CardMasker`

### Capa `domain`

Contiene las reglas de negocio y contratos principales de la aplicación.

Componentes principales:

- `PaymentRepository`
- `AuthorizePaymentUseCase`
- `AnnulTransactionUseCase`
- `ObserveTransactionsUseCase`
- `Transaction`

### Capa `presentation`

Contiene la UI en Jetpack Compose, estados de pantalla, ViewModels y navegación.

Componentes principales:

- `PaymentScreen`
- `HistoryScreen`
- `PaymentViewModel`
- `HistoryViewModel`
- `PaymentUiState`
- `HistoryUiState`
- `RedebanNavGraph`

### Capa `core`

Contiene elementos transversales reutilizables, como el resultado común de operaciones:

- `PaymentOperationResult.Loading`
- `PaymentOperationResult.Success`
- `PaymentOperationResult.Rejected`
- `PaymentOperationResult.NetworkError`

## Librerías utilizadas

| Librería | Uso |
|---|---|
| Jetpack Compose | Construcción completa de la interfaz declarativa. |
| Material 3 | Componentes visuales modernos. |
| Navigation Compose | Navegación entre pantalla de cobro e historial. |
| Lifecycle ViewModel Compose | Integración de ViewModels con Compose. |
| Coroutines | Ejecución asíncrona de operaciones de red y base de datos. |
| Flow | Observación reactiva del historial local. |
| Retrofit | Cliente HTTP para consumir la API. |
| OkHttp | Interceptor global para seguridad y logging de red. |
| Gson Converter | Serialización y deserialización JSON. |
| Room | Persistencia local robusta. |
| Hilt | Inyección de dependencias. |
| KSP | Procesamiento de anotaciones para Room y Hilt. |
| JUnit | Pruebas unitarias. |
| MockK | Mocks para casos de uso y repositorios. |
| Turbine | Pruebas de emisiones `Flow`. |
| Truth | Assertions legibles en pruebas. |
| Compose UI Test | Pruebas instrumentadas de UI. |

## Requisitos para ejecutar el proyecto

- Android Studio reciente.
- JDK configurado en la terminal o desde Android Studio.
- Android SDK instalado.
- Emulador o dispositivo físico con Android.
- Conexión a internet para consumir la API de pruebas.

## Configuración importante

El proyecto usa AGP con soporte Kotlin integrado y KSP. Para permitir la integración de source sets generados por KSP, se configuró en `gradle.properties`:

```properties
android.disallowKotlinSourceSets=false
```

Esta configuración permite que KSP genere correctamente los archivos necesarios para Room y Hilt en esta versión del proyecto.

## Cómo ejecutar la aplicación

Desde Android Studio:

1. Abrir el proyecto desde la carpeta raíz.
2. Esperar la sincronización de Gradle.
3. Seleccionar un emulador o dispositivo físico.
4. Ejecutar la app con el botón **Run**.

Desde terminal:

```bash
./gradlew clean
./gradlew assembleDebug
```

## Cómo correr las pruebas

Pruebas unitarias:

```bash
./gradlew testDebugUnitTest
```

Pruebas instrumentadas / UI Compose:

```bash
./gradlew connectedDebugAndroidTest
```

## Casos principales de prueba manual

| Caso | Monto | Resultado esperado |
|---|---:|---|
| Pago aprobado | `10000` | Transacción aprobada. |
| Pago rechazado | `99999` | Transacción rechazada por fondos insuficientes. |
| Historial | N/A | Debe listar transacciones locales. |
| Anulación | Transacción aprobada | Debe actualizarse a anulada. |
| Reintento de anulación | Transacción anulada | No debe permitir nueva anulación. |
| Rechazada | Transacción rechazada | No debe permitir anulación. |

## Decisiones técnicas

### Uso de Clean Architecture

Se separó el proyecto en capas para evitar que la UI dependa de detalles de red, base de datos o parsing de datos financieros. Esto facilita pruebas, mantenimiento y escalabilidad.

### Uso de MVVM

Los ViewModels administran el estado de cada pantalla y exponen información lista para ser consumida por Compose. La UI no ejecuta lógica de negocio directamente.

### Uso de Room + Flow

Room permite persistir el historial localmente y Flow permite que la UI reaccione automáticamente cuando una transacción cambia de estado, por ejemplo después de una anulación.

### Uso de Hilt

Hilt centraliza la creación de dependencias como Retrofit, OkHttp, Room y repositorios, reduciendo acoplamiento y facilitando pruebas.

### Uso de OkHttp Interceptor

El header `Authorization` se inyecta globalmente desde un interceptor. Esto cumple el requerimiento de seguridad y evita duplicar lógica en cada endpoint.

### Procesamiento de `hexData` fuera de la UI

La trama financiera se procesa en la capa de datos. La presentación solo recibe información procesada y segura para mostrar, como la tarjeta enmascarada.

## Entrega

Para entregar la prueba técnica, publicar el proyecto en un repositorio público de GitHub o GitLab y verificar que incluya:

- Código fuente completo.
- Este archivo `README.md` en la raíz del proyecto.
- Historial de commits semánticos.
- Pipeline básico de CI/CD.
- Pruebas unitarias y prueba de UI.

## Autor

Desarrollado por Santiago Portilla como solución para la prueba técnica Android de Redeban.
