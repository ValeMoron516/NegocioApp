### Buscar y filtrar productos
 
* **URL:** `/api/v1/productos`
* **Método HTTP:** `GET`
* **Descripción:** Obtiene una lista de productos que coinciden con los criterios de búsqueda y filtros especificados.
* **Parámetros de consulta (Query Params):**
  * `texto` (opcional, cadena): Término de búsqueda para el nombre o descripción del producto.
  * `categoria` (opcional, entero): ID de la categoría para filtrar.
  * `precio_min` (opcional, decimal): Límite inferior de precio.
  * `precio_max` (opcional, decimal): Límite superior de precio.
  * `page` (entero, opcional): Número de página a consultar (por defecto `1`).
  * `limit` (entero, opcional): Cantidad de registros a mostrar por página (por defecto `20`).

#### Ejemplo de Petición Completa
`GET /api/v1/productos?texto=monitor&categoria=1&precio_max=200000&page=1&limit=20`

#### Respuestas
* **Código:** `200` (Éxito)
* **Response Body:**
    ```json
    {
      "data": [
        {
          "id": 1,
          "negocio_id": 1,
          "nombre_negocio": "Negocio Pablito",
          "categoria_id": 1,
          "nombre_categoria": "Electronica",
          "nombre": "Monitor 24 pulgadas",
          "descripcion": "Monitor de 24 pulgadas 1920x1080 OLED",
          "precio": 149999,
          "stock": 10
        }
      ],
      "meta": {
        "totalItems": 1,
        "itemCount": 1,
        "itemsPerPage": 20,
        "totalPages": 1,
        "currentPage": 1
      }
    }
    ```

* **Código:** `200` (Éxito sin resultados / Filtros muy restrictivos)
* **Response Body:**
    ```json
    {
      "data": [],
      "meta": {
        "totalItems": 0,
        "itemCount": 0,
        "itemsPerPage": 20,
        "totalPages": 0,
        "currentPage": 1
      }
    }
    ```

##################################################

### Obtener producto por ID
* **URL:** `/api/v1/productos/{id}`
* **Método HTTP:** `GET`
* **Descripción:** Obtiene el producto por ID disponible en el sistema.

#### Respuestas
* **Código:** `200 OK` (Éxito)
* **Response Body:**
    ```json
    {
      "id": 1,
      "negocio_id": 1,
      "nombre_negocio": "Negocio Pablito",
      "categoria_id": 1,
      "nombre_categoria": "Electronica",
      "nombre": "Monitor 24 pulgadas",
      "descripcion": "Monitor de 24 pulgadas 1920x1080 OLED",
      "precio": 149999,
      "stock": 10
    }
    ```

* **Código:** `404 Not Found` (El producto con el ID provisto no existe)


##################################################

### Crear producto
* **URL:** `/api/v1/productos`
* **Método HTTP:** `POST`
* **Descripción:** Crea un nuevo producto en el sistema.
* **Request Body:**
    ```json
    {
      "negocio_id": 1,
      "nombre_negocio": "Negocio Pablito",
      "categoria_id": 1,
      "nombre_categoria": "Electronica",
      "nombre": "Monitor 24 pulgadas",
      "descripcion": "Monitor de 24 pulgadas 1920x1080 OLED",
      "precio": 149999,
      "stock": 10
    }
    ```

#### Respuestas
* **Código:** `201 Created` (Creado exitosamente)
* **Response Body:**
    ```json (registro creado)
    {
      "id": 1,
      "negocio_id": 1,
      "nombre_negocio": "Negocio Pablito",
      "categoria_id": 1,
      "nombre_categoria": "Electronica",
      "nombre": "Monitor 24 pulgadas",
      "descripcion": "Monitor de 24 pulgadas 1920x1080 OLED",
      "precio": 149999,
      "stock": 10
    }
    ```

* **Código:** `400 Bad Request` (Datos enviados inválidos o mal formados)

##################################################

### Actualizar producto
* **URL:** `/api/v1/productos/{id}`
* **Método HTTP:** `PATCH`
* **Descripción:** Actualiza el producto en el sistema.
* **Request Body:**
    ```json
    {
        "precio": 199999,
        "stock": 15
    }
    ```

#### Respuestas
* **Código:** `200 OK` (Actualizado exitosamente)
* **Response Body:**
    ```json (registro actualizado)
    {
      "id": 1,
      "negocio_id": 1,
      "nombre_negocio": "Negocio Pablito",
      "categoria_id": 1,
      "nombre_categoria": "Electronica",
      "nombre": "Monitor 24 pulgadas",
      "descripcion": "Monitor de 24 pulgadas 1920x1080 OLED",
      "precio": 199999,
      "stock": 15
    }
    ```

* **Código:** `400 Bad Request` (Datos enviados inválidos o mal formados)
* **Código:** `404 Not Found` (El producto con el ID provisto no existe)

##################################################

### Borrar producto
* **URL:** `/api/v1/productos/{id}`
* **Método HTTP:** `DELETE`
* **Descripción:** Elimina un producto del sistema.

#### Respuestas
* **Código:** `204 No Content` (Borrado exitosamente)
* **Código:** `404 Not Found` (El producto con el ID provisto no existe)



##################################################

### Subir imágenes de un producto
* **URL:** `/api/v1/productos/{id}/imagenes`
* **Método HTTP:** `POST`
* **Autenticación:** Bearer JWT. Solo el propietario del negocio del producto (o administrador autorizado) puede cargar imágenes.
* **Content-Type:** `multipart/form-data`
* **Campo:** `imagenes` (repetible, permite seleccionar varios archivos).
* **Formatos admitidos:** JPG, PNG y WebP. Máximo 8 MB por imagen, 30 MB por carga y 10 imágenes por producto.
* **Comportamiento:** crea `uploads/img/productos/{id}/` y/o `imagenes.json` si no existen. Agrega los nombres nuevos al manifiesto sin reemplazar las imágenes anteriores. La primera entrada sigue siendo la portada.

#### Ejemplo con curl
```bash
curl -X POST "http://localhost:8000/api/v1/productos/1/imagenes" \
  -H "Authorization: Bearer TU_TOKEN" \
  -F "imagenes=@portada.webp" \
  -F "imagenes=@lateral.webp"
```

#### Respuesta `201 Created`
```json
[
  "portada-existente.webp",
  "uuid-de-imagen-lateral.webp"
]
```

### Eliminar una imagen de un producto
* **URL:** `/api/v1/productos/{id}/imagenes?nombre={archivo}`
* **Método HTTP:** `DELETE`
* **Autenticación:** Bearer JWT. Solo el propietario del negocio del producto (o administrador autorizado).
* **Comportamiento:** elimina el archivo físico y su entrada de `imagenes.json`. Si se elimina la portada, la primera imagen restante pasa a ser la nueva portada.
* **Respuesta:** `200 OK` con la lista actualizada de nombres. `404 Not Found` si la imagen no pertenece al producto.

### Establecer la portada de un producto
* **URL:** `/api/v1/productos/{id}/imagenes/portada?nombre={archivo}`
* **Método HTTP:** `PUT`
* **Autenticación:** Bearer JWT. Solo el propietario del negocio del producto (o administrador autorizado).
* **Comportamiento:** mueve la imagen seleccionada al primer lugar de `imagenes.json`; por lo tanto, pasa a ser la portada que usan el catálogo y la vista de detalle.
* **Respuesta:** `200 OK` con la lista actualizada de nombres. `404 Not Found` si la imagen no pertenece al producto.
