# FastEat

## 1. Título y Datos del Proyecto

* **Nombre de la aplicación:** FastEat
* **PRD seleccionado:** PRD — Plataforma de pedidos y administración de menú con geolocalización en tiempo real
* **Estudiante:** ERICK ENRIQUE GARCIA HERNANDEZ
* **Carrera:** Ingeniería en Sistemas — Instituto Tecnológico de Querétaro (ITQ)
* **Periodo escolar:** Agosto – Diciembre 2026
* **Repositorio:** `https://github.com/l25140187-dotcom/FastEat-.git`

---

## 2. Visión General y Roles

**FastEat** resuelve la gestión ágil de pedidos de comida y disponibilidad del menú dentro de un radio de cobertura definido (**3 km**), separando las responsabilidades de compra y administración mediante una arquitectura de una sola actividad (`MainActivity`) con navegación basada en fragmentos (`Fragment`).

* **Rol Usuario (`UserMenuFragment`):** Permite verificar la distancia al local dentro del rango permitido (3 km), consultar los platillos disponibles cargados desde Firestore (`menu_items`) junto con sus imágenes, ajustar cantidades (`+` / `-`), calcular el total del pedido y enviar nuevas órdenes a la colección `ordenes`.
* **Rol Administrador (`AdminFragment`):** Centraliza la operación del negocio mostrando el conteo de pedidos registrados, la gestión de ítems del menú y el control/actualización del estado de entrega (`delivered`) de los pedidos en tiempo real.

---

## 3. Matriz de Requisitos Técnicos

| Módulo / Requisito                   |             Estado              | Implementación en el Proyecto                                                                                                                                                                                                          |
|:-------------------------------------|:-------------------------------:|:---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Autenticación / Selección de Rol** | Implementado (Selección de rol) | `RoleSelectionFragment` con `OnRoleSelectedListener` manejado en `MainActivity` para dirigir a `UserMenuFragment` o `AdminFragment` *(sin login de credenciales por usuario/correo en la versión actual)*.                             |
| **Persistencia NoSQL / Storage**     |          Implementado           | **Cloud Firestore** (`FirebaseFirestore`) en `OrderRepository` y repositorios de menú sobre las colecciones `ordenes` y `menu_items`, con carga de imágenes remotas vía `Glide` (`foto_url`).                                          |
| **Ubicación / GPS**                  |          Implementado           | `LocationRepository` y `UserMenuFragment` con solicitud de permisos (`ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION`) y validación de radio de **3 km**.                                                                             |
| **Notificaciones FCM**               |   Pendiente / No configurado    | Solicitud de permiso `POST_NOTIFICATIONS` en Android 13+ (`TIRAMISU`) preparada en `UserMenuFragment`; integración completa de Firebase Cloud Messaging por confirmar en el código base.                                               |
| **Arquitectura MVVM**                |          Implementado           | Separación en capas `model` (`MenuItem`, `Order`, `OrderItem`), `repository` (`OrderRepository`, `LocationRepository`, etc.), `viewmodel` (`OrderViewModel`, `MenuViewModel` con `LiveData` / `MediatorLiveData`) y `ui` (`Fragment`). |

---

## 4. Demostración Visual

* **Selección de Rol (`RoleSelectionFragment`):**

  ![Pantalla de selección de rol](docs/screendshorts/PruebaREADME4.jpeg)

* **Vista de Usuario y Menú (`UserMenuFragment`):**

  ![Vista de usuario con validación de radio de 3 km y menú](docs/screendshorts/PruebaREADME5.jpeg)

* **Panel de Administrador (`AdminFragment`):**

  ![Panel de administrador con pedidos y menú](docs/screendshorts/PruebaREADME3.jpeg)
---

## 5. Instrucciones de Compilación y Ejecución

### Prerrequisitos
* **Android Studio** (versión reciente compatible con Gradle y Android SDK actual).
* **JDK 17** configurado en Android Studio.
* **Android 8.0 (API 26) o superior** en emulador AVD o dispositivo físico (con servicios de Google Play y ubicación/GPS activos para pruebas de geocerca).

### Pasos para clonar y ejecutar
1. Clona el repositorio desde GitHub:
   ```bash
   git clone [https://github.com/l25140187-dotcom/FastEat-.git](https://github.com/l25140187-dotcom/FastEat-.git)
   cd FastEat-
