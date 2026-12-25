## Objetivo de la entrega
La entrega tiene como objetivo acceder acceder a una URL HTTP que devuelve JSON utilizando `HttpClient` de Java, controlar el método HTTP, el tiempo de espera, el código de estado y la lectura del cuerpo, así como deserializar la respuesta a objetos Java y serializarla posteriormente transformada en un fichero UTF-8 con `Gson`, separando comunicación HTTP, transformación de datos y escritura del resultado.

## Compilación y ejecución
En el IDE:
1. Descargar el proyecto, o clonarlo en IntelliJ u otro IDE de preferencia.
2. Recargar el proyecto Maven (`pom.xml`) para descargar la dependencia de Gson.
3. Situarse sobre el paquete `software.ulpgc.kata3` y ejecutar la clase `Main`.

Usando la terminal:
1. Moverse a la carpeta en la que se ha almacenado la entrega: `cd kata3`
2. `mvn clean compile`
3. Ejecutar: `java -cp target/classes software.ulpgc.kata3.Main`  
   O mejor: `mvn exec:java -Dexec.mainClass="software.ulpgc.kata3.Main"`

## Dependencias y versión de JDK
Para esta tercera kata se ha utilizado JDK 24, Maven como gestor y la librería **Gson** (`com.google.code.gson:gson`) para el parseo y la serialización JSON.

## Estructura de la entrega y clases principales  
En todas las repeticiones, la kata sigue la misma estructura:  
El proyecto sigue una Arquitectura Hexagonal dividida en las capas `domain` e `infrastructure`:
- **Modelos de dominio** (`Pokemon` y `PokemonHeightReport`, implementados como `record` por su inmutabilidad): modelan los datos externos de cada Pokémon que consume el cliente (`id`, `name`, `base_experience`, `height`, `weight`) y el resultado que ofrece la salida (`names`, `total_height`).
- **Operaciones** (`Operation<O>` y `GetTotalHeightOperation`): contienen la lógica de transformación que recibe la lista de objetos `Pokemon`, extrae sus nombres y calcula la suma de `height`.
- **Puertos** (`PokemonStorer`, `SummarySerializer<T>` y `DataFetcher`): interfaces que definen los contratos para obtener los Pokémon, serializar un informe y realizar peticiones de datos.
- **DTOs de infraestructura** (`PokemonEntryDTO` y `PokemonListResponseDTO`): `record` auxiliares para mapear la respuesta paginada inicial de PokéAPI (`results` con `name` y `url`).
- **Adaptadores** (`HttpDataFetcher`, `PokemonApiStorer` y `JsonSummarySerializer<T>`):
  - `HttpDataFetcher`: encapsula el uso de `HttpClient`, valida la URL y el código de estado HTTP antes de deserializar, y diferencia los errores HTTP, fallos de conexión, timeouts y respuestas JSON inválidas.
  - `PokemonAPIStorer`: consulta la lista de Pokémon en PokéAPI apoyándose en `DataFetcher` y obtiene el detalle de cada uno.
  - `JsonSummarySerializer<T>`: serializa el informe transformado a JSON con `Gson`, crea el directorio padre si no existe y escribe el fichero en UTF-8 (`data/summary.json`).
- **Clase `Main`**: se encarga de instanciar las clases anteriormente mencionadas y ejecutar el programa.

## Servicio consultado, contrato y ejemplo de entrada/salida
- **Servicio y URL**: PokéAPI (`https://pokeapi.co/api/v2/pokemon?limit=20`).
- **Contrato**: primero se realiza una petición `GET` a la URL base que devuelve una lista paginada en JSON (`results`) con el nombre y la URL de detalle de cada Pokémon. Después, se realiza una petición `GET` a cada una de esas URLs para obtener los datos del Pokémon.

**Ejemplo de JSON de entrada (`GET https://pokeapi.co/api/v2/pokemon?limit=1`):**
```json
{
  "results": [
    {
      "name": "bulbasaur",
      "url": "[https://pokeapi.co/api/v2/pokemon/1/](https://pokeapi.co/api/v2/pokemon/1/)"
    }
  ]
}
```

**Ejemplo de JSON de entrada de detalle del Pokémon (`GET https://pokeapi.co/api/v2/pokemon/1/`):**
```json
{
  "id": 1,
  "name": "bulbasaur",
  "base_experience": 64,
  "height": 7,
  "weight": 69
}
```

**Ejemplo de JSON de salida (`data/summary.json`):**
```json
{
  "names": [
    "bulbasaur"
  ],
  "total_exp": 64
}
```

## Flujo Git usado
El flujo Git consistió durante todo el desarrollo de la kata en el salto entre dos ramas principales: master y develop. 
En la rama develop se realizaban los cambios al código, y al terminar y comprobar el correcto funcionamiento de la implementación y los casos de prueba, se hacía el merge hacia la rama principal para posteriormente hacer el push.

Cada repetición se llevó a cabo en una rama develop distinta (develop, develop2 y develop3, concretamente). Se han subido también al repositorio para facilitar la visualización de la evolución del código conforme se iban realizando las repeticiones. La última repetición comparte, evidentemente, todos los commits con la rama master, dado el merge que se realizó antes del push.

De todas formas, por si no fuese lo suficientemente claro, se ha indicado en los commits el comienzo de cada una de las repeticiones.

## Repeticiones de la kata
- Repetición 1: Suma de la experiencia base de los 20 primeros Pokémon de la Pokédex
- Repetición 2: Suma del peso de los 20 primeros Pokémon de la Pokédex
- Repetición 3: Suma de la altura de los 20 primeros Pokémon de la Pokédex

## Evidencias de verificación o pruebas realizadas
Se probó el código realizando verificaciones manuales desde la clase `Main`, comprobando tanto el flujo normal contra PokéAPI (y comparando el JSON generado con el esperado) como los distintos escenarios de error controlados. Para repetir cualquiera de las comprobaciones en `Main`, basta con invocar `dataFetcher.fetchResponse(...)` con la URL correspondiente, o cambiar la URL en el Main.  
Aquí se pueden ver unos ejemplos que causan excepciones en el código. En la última versión se incluye un control de las excepciones que muestra un mensaje por pantalla, en lugar del mensaje por defecto.
- **Error HTTP (404)**: `"https://pokeapi.co/api/v2/pokemon/noexiste12345"`
- **Respuesta JSON inválida**: `"https://www.google.com"`
- **Fallo de conexión**: `"http://localhost:9999/test"`
- **Tiempo de espera agotado (timeout)**: `"https://httpbin.org/delay/2000"`, o cualquier número tras /delay/... que sea mayor que el timeout que se le pasa por parámetro a PokemonApiStorer.

A continuación se muestran los resultados de ejecución del código. En las excepciones se incluyen los mensajes de excepción por defecto y cómo los muestra el Main:  

**`data/summary.json`: resultado escrito en fichero tras el flujo normal contra PokéAPI**  

<img width="314" height="554" alt="imagen" src="https://github.com/user-attachments/assets/97894073-b638-4572-b05e-9487e75df040" />  

**Salida por consola: Error HTTP (404)**  

<img width="902" height="97" alt="imagen" src="https://github.com/user-attachments/assets/dab649fd-bf36-4fd8-b06d-b3c81cc9e14b" />  
<img width="853" height="95" alt="imagen" src="https://github.com/user-attachments/assets/8233eff3-be2f-4104-ba82-4a422f36618e" />  

**Salida por consola: Respuesta JSON inválida**  

<img width="1162" height="228" alt="imagen" src="https://github.com/user-attachments/assets/3bcf98fa-be21-4761-98d7-f4ef5fbec49b" />  
<img width="793" height="61" alt="imagen" src="https://github.com/user-attachments/assets/fb246622-a2e3-4893-88b9-ddde43ddc22c" />  

**Salida por consola: Fallo de conexión**  

<img width="925" height="235" alt="imagen" src="https://github.com/user-attachments/assets/77f87ce1-491e-4e7a-9507-3304304e0627" />  
<img width="738" height="65" alt="imagen" src="https://github.com/user-attachments/assets/122fd42c-68eb-47c9-aace-b4685fe44b49" />  

**Salida por consola: Tiempo de espera agotado (Timeout)**  

<img width="1109" height="181" alt="imagen" src="https://github.com/user-attachments/assets/33d2c3ed-359b-4fb2-af9e-bcd1de1635cd" />  
<img width="936" height="66" alt="imagen" src="https://github.com/user-attachments/assets/e0b8a823-04b1-428c-b1e6-6fb97c6221a5" />  

## Enlace al vídeo explicativo  
https://drive.google.com/file/d/1rkRfDkOHEj4ZdsC4G10ns0FHoaOs4Tzx/view?usp=sharing
