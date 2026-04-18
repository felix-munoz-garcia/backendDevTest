***

# 🚀 Similar Products Orchestrator 

Este proyecto es una solución técnica al reto de backend, consistente en un microservicio orquestador que combina datos de múltiples APIs para ofrecer información detallada de productos similares en tiempo real.

## 🏗️ Arquitectura de la Solución

La aplicación actúa como una **API Gateway** diseñada bajo un modelo no bloqueante:
1. **Recepción:** Recibe una petición con un `productId`.
2. **Orquestación:** Consulta la API de **Similar IDs** para obtener la lista de productos relacionados.
3. **Paralelismo:** Para cada ID obtenido, lanza peticiones concurrentes a la API de **Product Detail**.
4. **Agregación:** Combina todos los detalles y los devuelve en una única respuesta JSON optimizada.

---

### 💡 Punto Clave: Enfoque Reactivo
Se ha implementado con **Spring WebFlux** y **WebClient**. Esto permite procesar todas las llamadas a los detalles de productos de forma simultánea, reduciendo drásticamente el tiempo de respuesta total comparado con un enfoque secuencial.

---

## 🛠️ Stack Tecnológico

* **Backend:** Java 17 & Spring Boot 3.x (WebFlux).
* **Infraestructura de Mocks:** Contenedor `"simulado"`para emular las APIs externas.
* **Monitorización:** **Grafana** e **InfluxDB** para la visualización de métricas en tiempo real.
* **Testing de Carga:** **K6** para validación de rendimiento y SLAs.
* **Contenerización:** Docker & Docker-Compose.
* **Gestión:** Maven.

---

## 🚀 Guía de Ejecución

### 1. Levantar la Infraestructura (Mocks)
Desde la carpeta raíz del proyecto, ejecutar el siguiente comando para activar los contenedores:
```bash
docker-compose up -d simulado influxdb grafana
```

### 2. Ejecutar la Aplicación Spring Boot
Se recomienda abrir la carpeta similar-products-app con un IDE (IntelliJ IDEA o similares) y ejecutar la clase principal SimilarProductsApplication. Alternativamente, si dispone de Maven instalado:

```bash
cd similar-products-app
mvn spring-boot:run
```

### 3. Validación de Tests
Para verificar el cumplimiento de los requisitos de rendimiento (SLA), ejecutar el test de carga en una nueva terminal y desde la carpeta raíz del proyecto:
```bash
docker-compose run --rm k6 run scripts/test.js
```

---

## 📈 Decisiones de Diseño y Resiliencia

Se han aplicado patrones de diseño para asegurar que el servicio sea robusto:

* **Concurrencia Controlada:** Uso de `flatMap` para paralelizar las llamadas a la API de detalles.
* **Timeouts:** Se ha establecido un límite de **800ms** por petición externa para evitar que el servicio se degrade por culpa de dependencias lentas.
* **Gestión de Errores:** Implementación de `onErrorResume` a nivel de producto individual. Si un detalle falla, la API sigue devolviendo el resto de la lista en lugar de fallar por completo.
* **Configuración:** Puerto de salida configurado estrictamente en el **5000** según requerimientos.

---

## 📂 Estructura de Archivos

```text
.
├── shared/                 # Configuración compartida de los contenedores
├── similar-products-app/   # <--- Microservicio Principal (Spring Boot)
│   ├── src/                # Lógica de negocio y código fuente
│   ├── .mvn/               # Configuración del Maven Wrapper
│   ├── mvnw                # Script de ejecución para Linux/macOS
│   ├── mvnw.cmd            # Script de ejecución para Windows
│   ├── pom.xml             # Gestión de dependencias (Maven)
├── docker-compose.yaml     # Orquestación de servicios (Mocks, DB, Grafana)
├── existingApis.yaml       # Especificación de las APIs externas
├── similarProducts.yaml    # Contrato OpenAPI de este microservicio
├── LICENSE                 # Licencia del proyecto
└── README.md               # Documentación (Este archivo)
└── .gitignore              # Archivos excluidos del control de versiones

```

---